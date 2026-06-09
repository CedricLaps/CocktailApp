import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, effect, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs';
import { AuthService } from '../../core/services/auth.service';
import { RecipeRequestPayload } from '../../core/models/recipe.model';
import { RecipeStoreService } from '../../core/services/recipe-store.service';

@Component({
  selector: 'app-recipes',
  imports: [FormsModule],
  templateUrl: './recipes.component.html',
  styleUrl: './recipes.component.scss'
})
export class RecipesComponent implements OnInit {
  protected readonly store = inject(RecipeStoreService);
  protected readonly auth = inject(AuthService);
  protected readonly search = signal('');
  protected readonly category = signal('ALLE');
  protected readonly loadingCreate = signal(false);
  protected readonly createError = signal('');
  protected readonly createSuccess = signal('');
  protected readonly ratingBusy = signal<Record<string, boolean>>({});
  protected readonly ratingError = signal<Record<string, string>>({});
  protected readonly ratingSuccess = signal<Record<string, string>>({});
  protected readonly units = ['ML', 'CL', 'STUECK', 'GRAMM'] as const;

  protected readonly recipeForm = {
    name: '',
    description: '',
    instructions: '',
    categoryText: 'COCKTAIL, FRUCHTIG',
    ingredients: [
      { name: '', amount: 0, unit: 'CL' as 'ML' | 'CL' | 'STUECK' | 'GRAMM' },
      { name: '', amount: 0, unit: 'CL' as 'ML' | 'CL' | 'STUECK' | 'GRAMM' }
    ],
    global: false
    ,
    publicRecipe: true
  };

  protected readonly ratingForms = signal<Record<string, { stars: number; comment: string }>>({});

  constructor() {
    effect(() => {
      const session = this.auth.session();
      if (session) {
        this.loadRecipes();
        this.loadMyRecipes();
      } else {
        this.store.clearRecipes();
        this.loadRecipes();
      }
    });
  }

  ngOnInit(): void {
    this.loadRecipes();
    if (this.auth.isLoggedIn()) {
      this.loadMyRecipes();
    }
  }

  protected readonly filteredRecipes = computed(() =>
    this.store.recipes().filter((recipe) => {
      const searchTerm = this.search().toLowerCase();
      const matchesSearch =
        this.search().trim() === '' ||
        recipe.name.toLowerCase().includes(searchTerm) ||
        recipe.ingredients.some((ingredient) => ingredient.name.toLowerCase().includes(searchTerm));

      const matchesCategory = this.category() === 'ALLE' || recipe.categories.includes(this.category());
      return matchesSearch && matchesCategory;
    })
  );

  protected readonly filteredGlobalRecipes = computed(() =>
    this.filteredRecipes().filter((recipe) => recipe.global)
  );

  protected readonly filteredLocalRecipes = computed(() =>
    this.filteredRecipes().filter((recipe) => !recipe.global)
  );

  protected readonly filteredPublicRecipes = computed(() =>
    this.filteredLocalRecipes().filter((recipe) => recipe.publicRecipe)
  );

  protected readonly filteredPrivateRecipes = computed(() =>
    this.store.myRecipes().filter((recipe) => !recipe.global && !recipe.publicRecipe)
  );

  protected loadRecipes(): void {
    this.store
      .loadRecipes({
        name: this.search().trim() || undefined,
        category: this.category(),
        ingredient: this.search().trim() || undefined
      })
      .subscribe();
  }

  protected loadMyRecipes(): void {
    this.store.loadMyRecipes().subscribe();
  }

  protected submitRecipe(): void {
    this.createError.set('');
    this.createSuccess.set('');

    if (!this.auth.isLoggedIn()) {
      this.createError.set('Bitte zuerst einloggen, um eigene Rezepte anzulegen.');
      return;
    }

    const categories = this.recipeForm.categoryText
      .split(',')
      .map((value) => value.trim().toUpperCase())
      .filter(Boolean);

    const ingredients = this.recipeForm.ingredients
      .map((ingredient) => ({
        name: ingredient.name.trim(),
        amount: Number(ingredient.amount),
        unit: ingredient.unit
      }))
      .filter((ingredient) => ingredient.name && ingredient.amount > 0);

    if (
      !this.recipeForm.name.trim() ||
      !this.recipeForm.description.trim() ||
      !this.recipeForm.instructions.trim() ||
      categories.length === 0 ||
      ingredients.length === 0
    ) {
      this.createError.set('Bitte Name, Beschreibung, Anleitung, Kategorien und mindestens eine Zutat angeben.');
      return;
    }

    const payload: RecipeRequestPayload = {
      name: this.recipeForm.name.trim(),
      description: this.recipeForm.description.trim(),
      instructions: this.recipeForm.instructions.trim(),
      global: this.auth.isAdmin() ? this.recipeForm.global : false,
      publicRecipe: this.auth.isAdmin() ? (this.recipeForm.global || this.recipeForm.publicRecipe) : this.recipeForm.publicRecipe,
      categories,
      ingredients
    };

    this.loadingCreate.set(true);
    this.store
      .createRecipe(payload)
      .pipe(finalize(() => this.loadingCreate.set(false)))
      .subscribe({
        next: () => {
          this.createSuccess.set('Rezept erfolgreich gespeichert.');
          this.recipeForm.name = '';
          this.recipeForm.description = '';
          this.recipeForm.instructions = '';
          this.recipeForm.categoryText = 'COCKTAIL, FRUCHTIG';
          this.recipeForm.ingredients = [
            { name: '', amount: 0, unit: 'CL' },
            { name: '', amount: 0, unit: 'CL' }
          ];
          this.recipeForm.global = false;
          this.recipeForm.publicRecipe = true;
          this.loadMyRecipes();
        },
        error: (error: HttpErrorResponse) => {
          this.createError.set(
            typeof error.error?.message === 'string'
              ? error.error.message
              : 'Rezept konnte nicht gespeichert werden.'
          );
        }
      });
  }

  protected addIngredient(): void {
    this.recipeForm.ingredients.push({ name: '', amount: 0, unit: 'CL' });
  }

  protected removeIngredient(index: number): void {
    if (this.recipeForm.ingredients.length <= 1) {
      return;
    }
    this.recipeForm.ingredients.splice(index, 1);
  }

  protected ratingFormFor(recipeId: string): { stars: number; comment: string } {
    const existing = this.ratingForms()[recipeId];
    if (existing) {
      return existing;
    }

    const next = { stars: 5, comment: '' };
    this.ratingForms.update((forms) => ({ ...forms, [recipeId]: next }));
    return next;
  }

  protected submitRating(recipeId: string): void {
    if (!this.auth.isLoggedIn()) {
      this.ratingError.update((state) => ({ ...state, [recipeId]: 'Bitte zuerst einloggen.' }));
      return;
    }

    const form = this.ratingFormFor(recipeId);
    this.ratingError.update((state) => ({ ...state, [recipeId]: '' }));
    this.ratingSuccess.update((state) => ({ ...state, [recipeId]: '' }));
    this.ratingBusy.update((state) => ({ ...state, [recipeId]: true }));

    this.store
      .rateRecipe(recipeId, {
        stars: Number(form.stars),
        comment: form.comment.trim()
      })
      .pipe(
        finalize(() =>
          this.ratingBusy.update((state) => ({
            ...state,
            [recipeId]: false
          }))
        )
      )
      .subscribe({
        next: () => {
          this.ratingSuccess.update((state) => ({
            ...state,
            [recipeId]: 'Bewertung gespeichert.'
          }));
        },
        error: (error: HttpErrorResponse) => {
          this.ratingError.update((state) => ({
            ...state,
            [recipeId]:
              typeof error.error?.message === 'string'
                ? error.error.message
                : 'Bewertung konnte nicht gespeichert werden.'
          }));
        }
      });
  }
}
