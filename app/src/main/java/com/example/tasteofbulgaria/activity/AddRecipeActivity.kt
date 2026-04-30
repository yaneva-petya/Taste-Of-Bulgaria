package com.example.tasteofbulgaria.activity

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.tasteofbulgaria.R
import com.example.tasteofbulgaria.model.RecipeModel
import com.example.tasteofbulgaria.repository.FirebaseRepository

class AddRecipeActivity : AppCompatActivity() {

    private lateinit var repository: FirebaseRepository
    private var recipeId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_recipe)

        repository = FirebaseRepository()

        val tvTitle = findViewById<TextView>(R.id.tvAddRecipeScreenTitle)
        val etTitle = findViewById<EditText>(R.id.etRecipeTitle)
        val etRegion = findViewById<EditText>(R.id.etRecipeRegion)
        val etHistory = findViewById<EditText>(R.id.etRecipeHistory)
        val etIngredients = findViewById<EditText>(R.id.etRecipeIngredients)
        val etInstructions = findViewById<EditText>(R.id.etRecipeInstructions)
        val etCustoms = findViewById<EditText>(R.id.etRecipeCustoms)
        val etImageUrl = findViewById<EditText>(R.id.etRecipeImageUrl)
        val btnSave = findViewById<Button>(R.id.btnSaveRecipe)

        recipeId = intent.getStringExtra("recipeId") ?: ""

        if (recipeId.isNotBlank()) {
            tvTitle.text = "Редакция на рецепта"
            btnSave.text = "Запази промените"

            etTitle.setText(intent.getStringExtra("title") ?: "")
            etRegion.setText(intent.getStringExtra("region") ?: "")
            etHistory.setText(intent.getStringExtra("history") ?: "")
            etIngredients.setText(intent.getStringExtra("ingredients") ?: "")
            etInstructions.setText(intent.getStringExtra("instructions") ?: "")
            etCustoms.setText(intent.getStringExtra("customs") ?: "")
            etImageUrl.setText(intent.getStringExtra("imageUrl") ?: "")
        }

        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val region = etRegion.text.toString().trim()
            val history = etHistory.text.toString().trim()
            val ingredients = etIngredients.text.toString().trim()
            val instructions = etInstructions.text.toString().trim()
            val customs = etCustoms.text.toString().trim()
            val imageUrl = etImageUrl.text.toString().trim()

            if (title.isBlank() || region.isBlank() || history.isBlank() ||
                ingredients.isBlank() || instructions.isBlank() || customs.isBlank()
            ) {
                Toast.makeText(this, "Попълни всички задължителни полета", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val recipe = RecipeModel(
                id = recipeId,
                title = title,
                region = region,
                history = history,
                ingredients = ingredients,
                instructions = instructions,
                customs = customs,
                imageUrl = imageUrl
            )

            repository.createOrUpdateRecipe(recipe) { success ->
                Toast.makeText(
                    this,
                    if (success) {
                        if (recipeId.isBlank()) "Рецептата е добавена" else "Рецептата е обновена"
                    } else {
                        if (recipeId.isBlank()) "Грешка при добавяне" else "Грешка при редакция"
                    },
                    Toast.LENGTH_SHORT
                ).show()

                if (success) {
                    finish()
                }
            }
        }
    }
}