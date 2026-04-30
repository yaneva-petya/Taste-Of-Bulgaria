package com.example.tasteofbulgaria.model

data class RecipeModel(
    var id: String = "",
    var title: String = "",
    var region: String = "",
    var history: String = "",
    var ingredients: String = "",
    var instructions: String = "",
    var customs: String = "",
    var imageUrl: String = ""
)