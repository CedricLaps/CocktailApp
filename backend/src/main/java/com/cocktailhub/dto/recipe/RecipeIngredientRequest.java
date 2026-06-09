package com.cocktailhub.dto.recipe;

import com.cocktailhub.entity.Unit;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record RecipeIngredientRequest(
    @NotBlank String name,
    @NotNull @DecimalMin("0.01") BigDecimal amount,
    @NotNull Unit unit
) {
}
