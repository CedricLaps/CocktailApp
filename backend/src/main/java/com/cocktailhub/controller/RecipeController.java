package com.cocktailhub.controller;

import com.cocktailhub.dto.recipe.RatingRequest;
import com.cocktailhub.dto.recipe.RecipeRequest;
import com.cocktailhub.dto.recipe.RecipeResponse;
import com.cocktailhub.entity.Category;
import com.cocktailhub.service.RecipeService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recipes")
@RequiredArgsConstructor
public class RecipeController {

    private final RecipeService recipeService;

    @GetMapping
    public List<RecipeResponse> getRecipes(
        @RequestParam(required = false) String name,
        @RequestParam(required = false) String ingredient,
        @RequestParam(required = false) Category category,
        Principal principal
    ) {
        return recipeService.findAll(name, ingredient, category, principal != null ? principal.getName() : null);
    }

    @GetMapping("/{id}")
    public RecipeResponse getRecipe(@PathVariable UUID id, Principal principal) {
        return recipeService.findById(id, principal != null ? principal.getName() : null);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RecipeResponse createRecipe(@Valid @RequestBody RecipeRequest request, Principal principal) {
        return recipeService.create(request, principal.getName());
    }

    @PutMapping("/{id}")
    public RecipeResponse updateRecipe(@PathVariable UUID id, @Valid @RequestBody RecipeRequest request, Principal principal) {
        return recipeService.update(id, request, principal.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRecipe(@PathVariable UUID id, Principal principal) {
        recipeService.delete(id, principal.getName());
    }

    @PostMapping("/{id}/favorite")
    public RecipeResponse addFavorite(@PathVariable UUID id, Principal principal) {
        return recipeService.addFavorite(id, principal.getName());
    }

    @PostMapping("/{id}/ratings")
    public RecipeResponse addRating(@PathVariable UUID id, @Valid @RequestBody RatingRequest request, Principal principal) {
        return recipeService.rate(id, request, principal.getName());
    }
}
