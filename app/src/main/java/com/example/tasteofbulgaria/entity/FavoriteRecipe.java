package com.example.tasteofbulgaria.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "favorite_recipes")
public class FavoriteRecipe {

    @PrimaryKey
    @NonNull
    private String favoriteId;

    private String userId;
    private String recipeId;
    private String title;
    private String region;
    private String history;
    private String ingredients;
    private String instructions;
    private String customs;
    private String imageUrl;

    public FavoriteRecipe() {
    }

    @Ignore
    public FavoriteRecipe(
            @NonNull String favoriteId,
            String userId,
            String recipeId,
            String title,
            String region,
            String history,
            String ingredients,
            String instructions,
            String customs,
            String imageUrl
    ) {
        this.favoriteId = favoriteId;
        this.userId = userId;
        this.recipeId = recipeId;
        this.title = title;
        this.region = region;
        this.history = history;
        this.ingredients = ingredients;
        this.instructions = instructions;
        this.customs = customs;
        this.imageUrl = imageUrl;
    }

    @NonNull
    public String getFavoriteId() {
        return favoriteId;
    }

    public void setFavoriteId(@NonNull String favoriteId) {
        this.favoriteId = favoriteId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getRecipeId() {
        return recipeId;
    }

    public void setRecipeId(String recipeId) {
        this.recipeId = recipeId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getHistory() {
        return history;
    }

    public void setHistory(String history) {
        this.history = history;
    }

    public String getIngredients() {
        return ingredients;
    }

    public void setIngredients(String ingredients) {
        this.ingredients = ingredients;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public String getCustoms() {
        return customs;
    }

    public void setCustoms(String customs) {
        this.customs = customs;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}