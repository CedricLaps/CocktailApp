package com.cocktailhub.dto.recipe;

public record RatingResponse(
    String username,
    Integer stars,
    String comment
) {
}
