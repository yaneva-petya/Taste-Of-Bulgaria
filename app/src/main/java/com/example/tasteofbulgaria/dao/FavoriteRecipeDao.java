package com.example.tasteofbulgaria.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.tasteofbulgaria.entity.FavoriteRecipe;

import java.util.List;

@Dao
public interface FavoriteRecipeDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(FavoriteRecipe favoriteRecipe);

    @Query("SELECT * FROM favorite_recipes WHERE userId = :userId ORDER BY title ASC")
    List<FavoriteRecipe> getAllFavoritesByUser(String userId);

    @Query("SELECT * FROM favorite_recipes WHERE userId = :userId AND recipeId = :recipeId LIMIT 1")
    FavoriteRecipe getByUserAndRecipeId(String userId, String recipeId);

    @Query("DELETE FROM favorite_recipes WHERE userId = :userId AND recipeId = :recipeId")
    void deleteByUserAndRecipeId(String userId, String recipeId);

    @Query("DELETE FROM favorite_recipes WHERE userId = :userId")
    void deleteAllByUser(String userId);
}