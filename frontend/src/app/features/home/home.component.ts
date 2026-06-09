import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { RecipeStoreService } from '../../core/services/recipe-store.service';

@Component({
  selector: 'app-home',
  imports: [RouterLink],
  templateUrl: './home.component.html',
  styleUrl: './home.component.scss'
})
export class HomeComponent {
  protected readonly store = inject(RecipeStoreService);
}
