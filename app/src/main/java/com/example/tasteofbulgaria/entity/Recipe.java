package com.example.tasteofbulgaria.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "recipes")
public class Recipe {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "title")
    private String title;

    @ColumnInfo(name = "region")
    private String region;

    @ColumnInfo(name = "history")
    private String history;

    @ColumnInfo(name = "ingredients")
    private String ingredients;

    @ColumnInfo(name = "image_url")
    private String imageUrl;

    public Recipe() {
    }

    public Recipe(int id, String title, String region, String history, String ingredients, String imageUrl) {
        this.id = id;
        this.title = title;
        this.region = region;
        this.history = history;
        this.ingredients = ingredients;
        this.imageUrl = imageUrl;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }    public String getTitle() {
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

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}