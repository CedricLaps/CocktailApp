package com.cocktailhub.dto.recipe;

import com.cocktailhub.entity.Category;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record RecipeResponse(
    UUID id,
    String name,
    String description,
    String instructions,
    String author,
    boolean global,
    boolean publicRecipe,
    boolean editable,
    Set<Category> categories,
    List<RecipeIngredientResponse> ingredients,
    boolean favorite,
    Double averageRating,
    List<RatingResponse> ratings
) {
}
