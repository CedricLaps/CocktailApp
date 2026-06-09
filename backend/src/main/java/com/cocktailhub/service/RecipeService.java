package com.cocktailhub.service;

import com.cocktailhub.dto.recipe.RatingRequest;
import com.cocktailhub.dto.recipe.RatingResponse;
import com.cocktailhub.dto.recipe.RecipeIngredientRequest;
import com.cocktailhub.dto.recipe.RecipeIngredientResponse;
import com.cocktailhub.dto.recipe.RecipeRequest;
import com.cocktailhub.dto.recipe.RecipeResponse;
import com.cocktailhub.entity.Category;
import com.cocktailhub.entity.Favorite;
import com.cocktailhub.entity.Ingredient;
import com.cocktailhub.entity.Rating;
import com.cocktailhub.entity.Recipe;
import com.cocktailhub.entity.RecipeIngredient;
import com.cocktailhub.entity.User;
import com.cocktailhub.repository.FavoriteRepository;
import com.cocktailhub.repository.IngredientRepository;
import com.cocktailhub.repository.RatingRepository;
import com.cocktailhub.repository.RecipeRepository;
import com.cocktailhub.repository.UserRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class RecipeService {

    private final RecipeRepository recipeRepository;
    private final IngredientRepository ingredientRepository;
    private final FavoriteRepository favoriteRepository;
    private final RatingRepository ratingRepository;
    private final UserRepository userRepository;

    public List<RecipeResponse> findAll(String name, String ingredient, Category category, String username) {
        String normalizedName = normalize(name);
        String normalizedIngredient = normalize(ingredient);
        List<Recipe> recipes = recipeRepository.findAll().stream()
            .filter(recipe -> recipe.isGlobal() || recipe.isPublicRecipe())
            .filter(recipe -> matchesName(recipe, normalizedName))
            .filter(recipe -> matchesIngredient(recipe, normalizedIngredient))
            .filter(recipe -> matchesCategory(recipe, category))
            .toList();
        User currentUser = findUser(username);
        return recipes.stream().map(recipe -> toResponse(recipe, currentUser)).toList();
    }

    public RecipeResponse findById(UUID id, String username) {
        Recipe recipe = getRecipe(id);
        User currentUser = findUser(username);
        assertVisible(recipe, currentUser);
        return toResponse(recipe, currentUser);
    }

    public List<RecipeResponse> findMine(String username) {
        User currentUser = getRequiredUser(username);
        return recipeRepository.findByCreatedByUsername(username).stream()
            .map(recipe -> toResponse(recipe, currentUser))
            .toList();
    }

    @Transactional
    public RecipeResponse create(RecipeRequest request, String username) {
        User user = getRequiredUser(username);
        Recipe recipe = new Recipe();
        applyRecipe(request, recipe, user);
        return toResponse(recipeRepository.save(recipe), user);
    }

    @Transactional
    public RecipeResponse update(UUID id, RecipeRequest request, String username) {
        User user = getRequiredUser(username);
        Recipe recipe = getRecipe(id);
        assertOwnerOrAdmin(recipe, user);
        applyRecipe(request, recipe, recipe.getCreatedBy());
        return toResponse(recipeRepository.save(recipe), user);
    }

    public void delete(UUID id, String username) {
        User user = getRequiredUser(username);
        Recipe recipe = getRecipe(id);
        assertOwnerOrAdmin(recipe, user);
        recipeRepository.delete(recipe);
    }

    @Transactional
    public RecipeResponse addFavorite(UUID id, String username) {
        User user = getRequiredUser(username);
        Recipe recipe = getRecipe(id);
        assertVisible(recipe, user);
        favoriteRepository.findByUserAndRecipe(user, recipe).orElseGet(() -> {
            Favorite favorite = new Favorite();
            favorite.setUser(user);
            favorite.setRecipe(recipe);
            return favoriteRepository.save(favorite);
        });
        return toResponse(recipe, user);
    }

    @Transactional
    public RecipeResponse rate(UUID id, RatingRequest request, String username) {
        User user = getRequiredUser(username);
        Recipe recipe = getRecipe(id);
        assertVisible(recipe, user);
        Rating rating = ratingRepository.findByRecipeAndUser(recipe, user).orElseGet(Rating::new);
        rating.setRecipe(recipe);
        rating.setUser(user);
        rating.setStars(request.stars());
        rating.setComment(request.comment());
        ratingRepository.save(rating);
        return toResponse(recipe, user);
    }

    private void applyRecipe(RecipeRequest request, Recipe recipe, User owner) {
        boolean ownerIsAdmin = owner.getRoles().stream().anyMatch(role -> role.name().equals("ADMIN"));
        recipe.setName(request.name());
        recipe.setDescription(request.description());
        recipe.setInstructions(request.instructions());
        recipe.setGlobal(ownerIsAdmin && request.global());
        recipe.setPublicRecipe(ownerIsAdmin ? (request.global() || request.publicRecipe()) : request.publicRecipe());
        recipe.setCategories(request.categories());
        recipe.setCreatedBy(owner);

        List<RecipeIngredient> recipeIngredients = new ArrayList<>();
        for (RecipeIngredientRequest ingredientRequest : request.ingredients()) {
            Ingredient ingredient = ingredientRepository.findByNameIgnoreCase(ingredientRequest.name())
                .orElseGet(() -> {
                    Ingredient newIngredient = new Ingredient();
                    newIngredient.setName(ingredientRequest.name().trim());
                    return ingredientRepository.save(newIngredient);
                });

            RecipeIngredient recipeIngredient = new RecipeIngredient();
            recipeIngredient.setRecipe(recipe);
            recipeIngredient.setIngredient(ingredient);
            recipeIngredient.setAmount(ingredientRequest.amount());
            recipeIngredient.setUnit(ingredientRequest.unit());
            recipeIngredients.add(recipeIngredient);
        }

        recipe.setIngredients(recipeIngredients);
    }

    private Recipe getRecipe(UUID id) {
        return recipeRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found"));
    }

    private User getRequiredUser(String username) {
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private User findUser(String username) {
        if (username == null || username.isBlank()) {
            return null;
        }
        return userRepository.findByUsername(username).orElse(null);
    }

    private RecipeResponse toResponse(Recipe recipe, User currentUser) {
        List<Rating> ratings = ratingRepository.findByRecipe(recipe);
        boolean favorite = currentUser != null && favoriteRepository.findByUserAndRecipe(currentUser, recipe).isPresent();
        double average = ratings.stream().mapToInt(Rating::getStars).average().orElse(0);

        return new RecipeResponse(
            recipe.getId(),
            recipe.getName(),
            recipe.getDescription(),
            recipe.getInstructions(),
            recipe.getCreatedBy().getUsername(),
            recipe.isGlobal(),
            recipe.isPublicRecipe(),
            currentUser != null && canEdit(recipe, currentUser),
            recipe.getCategories(),
            recipe.getIngredients().stream()
                .map(item -> new RecipeIngredientResponse(item.getIngredient().getName(), item.getAmount(), item.getUnit()))
                .toList(),
            favorite,
            ratings.isEmpty() ? null : average,
            ratings.stream()
                .map(rating -> new RatingResponse(rating.getUser().getUsername(), rating.getStars(), rating.getComment()))
                .toList()
        );
    }

    private void assertOwnerOrAdmin(Recipe recipe, User user) {
        if (!canEdit(recipe, user)) {
            throw new AccessDeniedException("You are not allowed to modify this recipe");
        }
    }

    private boolean canEdit(Recipe recipe, User user) {
        boolean isOwner = recipe.getCreatedBy().getId().equals(user.getId());
        boolean isAdmin = user.getRoles().stream().anyMatch(role -> role.name().equals("ADMIN"));
        return isOwner || isAdmin;
    }

    private boolean matchesName(Recipe recipe, String name) {
        if (name == null) {
            return true;
        }
        return recipe.getName().toLowerCase(Locale.ROOT).contains(name);
    }

    private boolean matchesIngredient(Recipe recipe, String ingredient) {
        if (ingredient == null) {
            return true;
        }
        return recipe.getIngredients().stream()
            .anyMatch(item -> item.getIngredient().getName().toLowerCase(Locale.ROOT).contains(ingredient));
    }

    private boolean matchesCategory(Recipe recipe, Category category) {
        if (category == null) {
            return true;
        }
        return recipe.getCategories().contains(category);
    }

    private void assertVisible(Recipe recipe, User user) {
        if (recipe.isGlobal() || recipe.isPublicRecipe()) {
            return;
        }

        if (user != null && canEdit(recipe, user)) {
            return;
        }

        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This recipe is private");
    }

    private String emptyToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private String normalize(String value) {
        String normalized = emptyToNull(value);
        return normalized == null ? null : normalized.toLowerCase(Locale.ROOT);
    }
}
