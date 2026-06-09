package com.cocktailhub.dto.recipe;

import com.cocktailhub.entity.Category;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Set;

public record RecipeRequest(
    @NotBlank String name,
    @NotBlank String description,
    @NotBlank String instructions,
    boolean global,
    boolean publicRecipe,
    @NotNull @NotEmpty Set<Category> categories,
    @NotNull @NotEmpty @Valid List<RecipeIngredientRequest> ingredients
) {
}
