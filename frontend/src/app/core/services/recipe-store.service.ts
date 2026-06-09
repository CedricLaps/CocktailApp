import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { finalize, tap } from 'rxjs';
import { Recipe, RecipeRequestPayload } from '../models/recipe.model';

@Injectable({ providedIn: 'root' })
export class RecipeStoreService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/api/recipes';

  private readonly recipesState = signal<Recipe[]>([]);
  private readonly myRecipesState = signal<Recipe[]>([]);
  private readonly loadingState = signal(false);

  readonly recipes = computed(() => this.recipesState());
  readonly myRecipes = computed(() => this.myRecipesState());
  readonly isLoading = computed(() => this.loadingState());
  readonly globalRecipes = computed(() => this.recipesState().filter((recipe) => recipe.global));
  readonly localRecipes = computed(() => this.recipesState().filter((recipe) => !recipe.global));

  loadRecipes(filters?: { name?: string; category?: string; ingredient?: string }) {
    this.loadingState.set(true);

    let params = new HttpParams();
    if (filters?.name) {
      params = params.set('name', filters.name);
    }
    if (filters?.category && filters.category !== 'ALLE') {
      params = params.set('category', filters.category);
    }
    if (filters?.ingredient) {
      params = params.set('ingredient', filters.ingredient);
    }

    return this.http.get<Recipe[]>(this.apiUrl, { params }).pipe(
      tap((recipes) => this.recipesState.set(recipes)),
      finalize(() => this.loadingState.set(false))
    );
  }

  createRecipe(payload: RecipeRequestPayload) {
    return this.http.post<Recipe>(this.apiUrl, payload).pipe(
      tap((recipe) => {
        this.recipesState.update((recipes) => [recipe, ...recipes]);
        this.myRecipesState.update((recipes) => [recipe, ...recipes]);
      })
    );
  }

  rateRecipe(recipeId: string, payload: { stars: number; comment: string }) {
    return this.http.post<Recipe>(`${this.apiUrl}/${recipeId}/ratings`, payload).pipe(
      tap((updatedRecipe) =>
        {
          this.recipesState.update((recipes) =>
            recipes.map((recipe) => (recipe.id === updatedRecipe.id ? updatedRecipe : recipe))
          );
          this.myRecipesState.update((recipes) =>
            recipes.map((recipe) => (recipe.id === updatedRecipe.id ? updatedRecipe : recipe))
          );
        }
      )
    );
  }

  loadMyRecipes() {
    return this.http.get<Recipe[]>('http://localhost:8080/api/me/recipes').pipe(
      tap((recipes) => this.myRecipesState.set(recipes))
    );
  }

  clearRecipes(): void {
    this.recipesState.set([]);
    this.myRecipesState.set([]);
  }
}
