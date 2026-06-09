import { Routes } from '@angular/router';
import { AuthComponent } from './features/auth/auth.component';
import { HomeComponent } from './features/home/home.component';
import { RecipesComponent } from './features/recipes/recipes.component';

export const routes: Routes = [
  { path: '', component: HomeComponent, title: 'CocktailHub' },
  { path: 'auth', component: AuthComponent, title: 'Login | CocktailHub' },
  { path: 'recipes', component: RecipesComponent, title: 'Rezepte | CocktailHub' },
  { path: '**', redirectTo: '' }
];
