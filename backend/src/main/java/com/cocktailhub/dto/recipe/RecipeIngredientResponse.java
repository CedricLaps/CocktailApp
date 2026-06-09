package com.cocktailhub.dto.recipe;

import com.cocktailhub.entity.Unit;
import java.math.BigDecimal;

public record RecipeIngredientResponse(
    String name,
    BigDecimal amount,
    Unit unit
) {
}
