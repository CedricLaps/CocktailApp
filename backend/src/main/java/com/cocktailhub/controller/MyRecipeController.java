package com.cocktailhub.controller;

import com.cocktailhub.dto.recipe.RecipeResponse;
import com.cocktailhub.service.RecipeService;
import java.security.Principal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class MyRecipeController {

    private final RecipeService recipeService;

    @GetMapping("/recipes")
    public List<RecipeResponse> getMyRecipes(Principal principal) {
        return recipeService.findMine(principal.getName());
    }
}
