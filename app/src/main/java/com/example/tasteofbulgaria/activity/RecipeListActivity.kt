package com.example.tasteofbulgaria.activity

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ListView
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.tasteofbulgaria.AppDatabase
import com.example.tasteofbulgaria.R
import com.example.tasteofbulgaria.adapter.RecipeAdapter
import com.example.tasteofbulgaria.entity.FavoriteRecipe
import com.example.tasteofbulgaria.model.RecipeModel
import com.example.tasteofbulgaria.repository.FirebaseRepository
import com.example.tasteofbulgaria.util.SessionManager
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class RecipeListActivity : AppCompatActivity() {

    private lateinit var spinnerRegions: Spinner
    private lateinit var listViewRecipes: ListView
    private lateinit var etSearchRecipes: EditText

    private lateinit var repository: FirebaseRepository
    private lateinit var appDatabase: AppDatabase
    private lateinit var sessionManager: SessionManager

    private var allRecipes: List<RecipeModel> = emptyList()
    private var filteredRecipes: List<RecipeModel> = emptyList()
    private var favoriteRecipeIds: Set<String> = emptySet()
    private var isAdmin: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recipe_list)

        spinnerRegions = findViewById(R.id.spinnerRegions)
        listViewRecipes = findViewById(R.id.listViewRecipes)
        etSearchRecipes = findViewById(R.id.etSearchRecipes)

        repository = FirebaseRepository()
        appDatabase = AppDatabase.getInstance(this)
        sessionManager = SessionManager(this)
        isAdmin = sessionManager.getUserRole() == "ADMIN"

        setupRegionSpinner()
        setupSearch()

        listViewRecipes.setOnItemClickListener { _, _, position, _ ->
            val recipe = filteredRecipes[position]
            openRecipeDetails(recipe)
        }

        loadRecipes()
    }

    override fun onResume() {
        super.onResume()

        if (isAdmin) {
            favoriteRecipeIds = emptySet()
            applyFilters()
        } else {
            loadFavoritesForCurrentUser {
                applyFilters()
            }
        }
    }

    private fun setupSearch() {
        etSearchRecipes.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                applyFilters()
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun setupRegionSpinner() {
        val regions = listOf(
            "Всички региони",
            "Шопски регион",
            "Родопски регион",
            "Пирински регион",
            "Северняшки регион",
            "Добруджански регион",
            "Тракийски регион"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            regions
        )

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerRegions.adapter = adapter

        spinnerRegions.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                applyFilters()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun loadRecipes() {
        repository.loadRecipes { recipes ->
            runOnUiThread {
                allRecipes = recipes

                if (isAdmin) {
                    favoriteRecipeIds = emptySet()
                    applyFilters()
                } else {
                    loadFavoritesForCurrentUser {
                        applyFilters()
                    }
                }
            }
        }
    }

    private fun loadFavoritesForCurrentUser(onDone: () -> Unit) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid

        if (userId.isNullOrBlank()) {
            favoriteRecipeIds = emptySet()
            onDone()
            return
        }

        lifecycleScope.launch {
            val favorites = withContext(Dispatchers.IO) {
                appDatabase.favoriteRecipeDao().getAllFavoritesByUser(userId)
            }

            favoriteRecipeIds = favorites.map { it.recipeId }.toSet()
            onDone()
        }
    }

    private fun applyFilters() {
        val selectedRegion = spinnerRegions.selectedItem?.toString() ?: "Всички региони"
        val searchQuery = etSearchRecipes.text.toString().trim()

        filteredRecipes = allRecipes.filter { recipe ->
            val matchesRegion = matchesSelectedRegion(recipe.region, selectedRegion)

            val matchesSearch = searchQuery.isBlank() ||
                recipe.title.contains(searchQuery, ignoreCase = true) ||
                recipe.region.contains(searchQuery, ignoreCase = true)

            matchesRegion && matchesSearch
        }

        setupAdapter()
    }

    private fun setupAdapter() {
        listViewRecipes.adapter = RecipeAdapter(
            context = this,
            items = filteredRecipes,
            favoriteRecipeIds = favoriteRecipeIds,
            isAdmin = isAdmin,
            onFavoriteClick = { recipe ->
                toggleFavorite(recipe)
            }
        )
    }

    private fun toggleFavorite(recipe: RecipeModel) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid

        if (userId.isNullOrBlank()) {
            Toast.makeText(
                this,
                "Няма активен потребител.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        lifecycleScope.launch {
            val existing = withContext(Dispatchers.IO) {
                appDatabase.favoriteRecipeDao().getByUserAndRecipeId(userId, recipe.id)
            }

            if (existing == null) {
                withContext(Dispatchers.IO) {
                    val favoriteRecipe = FavoriteRecipe(
                        "${userId}_${recipe.id}",
                        userId,
                        recipe.id,
                        recipe.title,
                        recipe.region,
                        recipe.history,
                        recipe.ingredients,
                        recipe.instructions,
                        recipe.customs,
                        recipe.imageUrl
                    )

                    appDatabase.favoriteRecipeDao().insert(favoriteRecipe)
                }

                Toast.makeText(
                    this@RecipeListActivity,
                    "Рецептата беше добавена в любими.",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                withContext(Dispatchers.IO) {
                    appDatabase.favoriteRecipeDao()
                        .deleteByUserAndRecipeId(userId, recipe.id)
                }

                Toast.makeText(
                    this@RecipeListActivity,
                    "Рецептата беше премахната от любими.",
                    Toast.LENGTH_SHORT
                ).show()
            }

            loadFavoritesForCurrentUser {
                applyFilters()
            }
        }
    }

    private fun openRecipeDetails(recipe: RecipeModel) {
        val intent = Intent(this, RecipeDetailsActivity::class.java).apply {
            putExtra("recipeId", recipe.id)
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

    private fun matchesSelectedRegion(recipeRegion: String, selectedRegion: String): Boolean {
        if (selectedRegion == "Всички региони") return true

        val recipeNorm = normalizeRegion(recipeRegion)
        val selectedNorm = normalizeRegion(selectedRegion)

        return recipeNorm == selectedNorm
    }

    private fun normalizeRegion(value: String): String {
        val text = value.trim().lowercase(Locale.ROOT)

        return when {
            text.contains("шоп") || text.contains("шоплук") -> "shop"
            text.contains("родоп") -> "rodopi"
            text.contains("пирин") -> "pirin"
            text.contains("север") || text.contains("северня") -> "sever"
            text.contains("добруд") -> "dobrudja"
            text.contains("траки") -> "trakia"
            else -> text
        }
    }
}