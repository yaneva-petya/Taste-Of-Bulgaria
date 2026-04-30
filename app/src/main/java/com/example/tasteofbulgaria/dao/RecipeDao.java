package com.example.tasteofbulgaria.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.tasteofbulgaria.entity.Recipe;
import java.util.List;

@Dao
public interface RecipeDao {

    @Insert
    long insert(Recipe recipe);

    @Update
    void update(Recipe recipe);

    @Delete
    void delete(Recipe recipe);

    @Query("SELECT * FROM recipes")
    List<Recipe> getAllRecipes();

    @Query("SELECT * FROM recipes WHERE region = :regionName")
    List<Recipe> getRecipesByRegion(String regionName);

    @Query("SELECT * FROM recipes WHERE id = :recipeId LIMIT 1")
    Recipe getRecipeById(int recipeId);
}