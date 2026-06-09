export interface RecipeIngredient {
  name: string;
  amount: number;
  unit: 'ML' | 'CL' | 'STUECK' | 'GRAMM';
}

export interface Rating {
  username: string;
  stars: number;
  comment: string;
}

export interface Recipe {
  id: string;
  name: string;
  description: string;
  instructions: string;
  author: string;
  global: boolean;
  publicRecipe: boolean;
  editable: boolean;
  categories: string[];
  ingredients: RecipeIngredient[];
  favorite: boolean;
  averageRating: number | null;
  ratings: Rating[];
}

export interface RecipeRequestPayload {
  name: string;
  description: string;
  instructions: string;
  global: boolean;
  publicRecipe: boolean;
  categories: string[];
  ingredients: RecipeIngredient[];
}
