package com.cocktailhub.repository;

import com.cocktailhub.entity.Category;
import com.cocktailhub.entity.Recipe;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RecipeRepository extends JpaRepository<Recipe, UUID> {

    @Override
    @EntityGraph(attributePaths = {"createdBy", "categories", "ingredients", "ingredients.ingredient"})
    List<Recipe> findAll();

    @Override
    @EntityGraph(attributePaths = {"createdBy", "categories", "ingredients", "ingredients.ingredient"})
    Optional<Recipe> findById(UUID id);

    @EntityGraph(attributePaths = {"createdBy", "categories", "ingredients", "ingredients.ingredient"})
    List<Recipe> findByCreatedByUsername(String username);

    @Query("""
        select distinct r from Recipe r
        left join r.ingredients ri
        left join ri.ingredient i
        left join r.categories c
        where (:name is null or lower(r.name) like lower(concat('%', :name, '%')))
        and (:ingredient is null or lower(i.name) like lower(concat('%', :ingredient, '%')))
        and (:category is null or c = :category)
        and (r.global = true or r.publicRecipe = true)
        """)
    @EntityGraph(attributePaths = {"createdBy", "categories", "ingredients", "ingredients.ingredient"})
    List<Recipe> searchPublic(
        @Param("name") String name,
        @Param("ingredient") String ingredient,
        @Param("category") Category category
    );

    @Query("""
        select distinct r from Recipe r
        left join r.ingredients ri
        left join ri.ingredient i
        left join r.categories c
        left join r.createdBy cb
        where (:name is null or lower(r.name) like lower(concat('%', :name, '%')))
        and (:ingredient is null or lower(i.name) like lower(concat('%', :ingredient, '%')))
        and (:category is null or c = :category)
        and (
            r.global = true
            or r.publicRecipe = true
            or (:username is not null and cb.username = :username)
        )
        """)
    @EntityGraph(attributePaths = {"createdBy", "categories", "ingredients", "ingredients.ingredient"})
    List<Recipe> search(
        @Param("name") String name,
        @Param("ingredient") String ingredient,
        @Param("category") Category category,
        @Param("username") String username
    );
}
