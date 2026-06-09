package com.cocktailhub.repository;

import com.cocktailhub.entity.Rating;
import com.cocktailhub.entity.Recipe;
import com.cocktailhub.entity.User;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RatingRepository extends JpaRepository<Rating, UUID> {

    List<Rating> findByRecipe(Recipe recipe);

    Optional<Rating> findByRecipeAndUser(Recipe recipe, User user);
}
