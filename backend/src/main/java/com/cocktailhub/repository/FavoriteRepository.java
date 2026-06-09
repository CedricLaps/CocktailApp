package com.cocktailhub.repository;

import com.cocktailhub.entity.Favorite;
import com.cocktailhub.entity.Recipe;
import com.cocktailhub.entity.User;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FavoriteRepository extends JpaRepository<Favorite, UUID> {

    List<Favorite> findByUser(User user);

    Optional<Favorite> findByUserAndRecipe(User user, Recipe recipe);
}
