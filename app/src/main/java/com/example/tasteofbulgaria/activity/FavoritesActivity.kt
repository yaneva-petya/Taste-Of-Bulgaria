package com.example.tasteofbulgaria.activity

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.tasteofbulgaria.AppDatabase
import com.example.tasteofbulgaria.R
import com.example.tasteofbulgaria.adapter.FavoriteAdapter
import com.example.tasteofbulgaria.entity.FavoriteRecipe
import com.example.tasteofbulgaria.repository.FirebaseRepository
import com.example.tasteofbulgaria.util.SessionManager
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FavoritesActivity : AppCompatActivity() {

    private lateinit var listViewFavorites: ListView
    private lateinit var etSearchFavorites: EditText
    private lateinit var database: AppDatabase
    private lateinit var repository: FirebaseRepository
    private lateinit var sessionManager: SessionManager

    private var allFavorites: List<FavoriteRecipe> = emptyList()
    private var filteredFavorites: List<FavoriteRecipe> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sessionManager = SessionManager(this)

        if (sessionManager.getUserRole() == "ADMIN") {
            Toast.makeText(
                this,
                "Администраторът няма достъп до Любими рецепти.",
                Toast.LENGTH_SHORT
            ).show()
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_favorites)

        listViewFavorites = findViewById(R.id.listViewFavorites)
        etSearchFavorites = findViewById(R.id.etSearchFavorites)
        database = AppDatabase.getInstance(this)
        repository = FirebaseRepository()

        etSearchFavorites.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                applySearch()
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    override fun onResume() {
        super.onResume()
        syncAndLoadFavorites()
    }

    private fun syncAndLoadFavorites() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid

        if (userId.isNullOrBlank()) {
            allFavorites = emptyList()
            filteredFavorites = emptyList()
            setupAdapter()
            return
        }

        lifecycleScope.launch {
            val localFavorites = withContext(Dispatchers.IO) {
                database.favoriteRecipeDao().getAllFavoritesByUser(userId)
            }

            repository.loadRecipes { firebaseRecipes ->
                lifecycleScope.launch {
                    val existingIds = firebaseRecipes.map { it.id }.toSet()

                    val validFavorites = localFavorites.filter { favorite ->
                        favorite.recipeId in existingIds
                    }

                    val removedFavorites = localFavorites.filter { favorite ->
                        favorite.recipeId !in existingIds
                    }

                    if (removedFavorites.isNotEmpty()) {
                        withContext(Dispatchers.IO) {
                            removedFavorites.forEach { favorite ->
                                database.favoriteRecipeDao()
                                    .deleteByUserAndRecipeId(userId, favorite.recipeId)
                            }
                        }
                    }

                    allFavorites = validFavorites
                    applySearch()

                    if (removedFavorites.isNotEmpty()) {
                        Toast.makeText(
                            this@FavoritesActivity,
                            "Несъществуващите рецепти бяха премахнати от любими.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    private fun applySearch() {
        val query = etSearchFavorites.text.toString().trim()

        filteredFavorites = allFavorites.filter { favorite ->
            query.isBlank() || favorite.title.contains(query, ignoreCase = true)
        }

        setupAdapter()
    }

    private fun setupAdapter() {
        listViewFavorites.adapter = FavoriteAdapter(
            context = this,
            items = filteredFavorites,
            onRecipeClick = { recipe ->
                openRecipeDetails(recipe)
            },
            onRemoveClick = { recipe ->
                removeFromFavorites(recipe)
            }
        )
    }

    private fun openRecipeDetails(recipe: FavoriteRecipe) {
        val intent = Intent(this, RecipeDetailsActivity::class.java).apply {
            putExtra("recipeId", recipe.recipeId)
            putExtra("title", recipe.title)
            putExtra("region", recipe.region)
            putExtra("history", recipe.history)
            putExtra("ingredients", recipe.ingredients)
            putExtra("instructions", recipe.instructions)
            putExtra("customs", recipe.customs)
            putExtra("imageUrl", recipe.imageUrl)
        }

        startActivity(intent)
    }

    private fun removeFromFavorites(recipe: FavoriteRecipe) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                database.favoriteRecipeDao()
                    .deleteByUserAndRecipeId(userId, recipe.recipeId)
            }

            Toast.makeText(
                this@FavoritesActivity,
                "Рецептата беше премахната от любими.",
                Toast.LENGTH_SHORT
            ).show()

            syncAndLoadFavorites()
        }
    }
}