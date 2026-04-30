package com.example.tasteofbulgaria.activity

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.tasteofbulgaria.R
import com.example.tasteofbulgaria.model.CommentModel
import com.example.tasteofbulgaria.model.EventModel
import com.example.tasteofbulgaria.model.RecipeModel
import com.example.tasteofbulgaria.repository.FirebaseRepository
import com.example.tasteofbulgaria.util.SessionManager

class AdminPanelActivity : AppCompatActivity() {

    private lateinit var repository: FirebaseRepository
    private lateinit var sessionManager: SessionManager

    private lateinit var tvRecipesHeader: TextView
    private lateinit var tvEventsHeader: TextView
    private lateinit var tvCommentsHeader: TextView

    private lateinit var layoutRecipesSection: LinearLayout
    private lateinit var layoutEventsSection: LinearLayout
    private lateinit var layoutCommentsSection: LinearLayout

    private lateinit var layoutRecipesContainer: LinearLayout
    private lateinit var layoutEventsContainer: LinearLayout
    private lateinit var layoutNegativeCommentsContainer: LinearLayout

    private lateinit var btnCreateRecipe: Button
    private lateinit var btnCreateEvent: Button
    private lateinit var etSearchRecipes: EditText
    private lateinit var etSearchEvents: EditText

    private var visibleRecipeDeleteButton: ImageButton? = null
    private var visibleEventDeleteButton: ImageButton? = null
    private var visibleCommentDeleteButton: ImageButton? = null

    private var allRecipes: List<RecipeModel> = emptyList()
    private var allEvents: List<EventModel> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sessionManager = SessionManager(this)
        if (sessionManager.getUserRole() != "ADMIN") {
            finish()
            return
        }

        setContentView(R.layout.activity_admin_panel)

        repository = FirebaseRepository()

        tvRecipesHeader = findViewById(R.id.tvRecipesHeader)
        tvEventsHeader = findViewById(R.id.tvEventsHeader)
        tvCommentsHeader = findViewById(R.id.tvCommentsHeader)

        layoutRecipesSection = findViewById(R.id.layoutRecipesSection)
        layoutEventsSection = findViewById(R.id.layoutEventsSection)
        layoutCommentsSection = findViewById(R.id.layoutCommentsSection)

        layoutRecipesContainer = findViewById(R.id.layoutRecipesContainer)
        layoutEventsContainer = findViewById(R.id.layoutEventsContainer)
        layoutNegativeCommentsContainer = findViewById(R.id.layoutNegativeCommentsContainer)

        btnCreateRecipe = findViewById(R.id.btnCreateRecipe)
        btnCreateEvent = findViewById(R.id.btnCreateEvent)
        etSearchRecipes = findViewById(R.id.etSearchRecipes)
        etSearchEvents = findViewById(R.id.etSearchEvents)

        setupExpandableSections()
        setupSearch()

        btnCreateRecipe.setOnClickListener {
            startActivity(Intent(this, AddRecipeActivity::class.java))
        }

        btnCreateEvent.setOnClickListener {
            startActivity(Intent(this, AddEventActivity::class.java))
        }

        loadRecipes()
        loadEvents()
        loadNegativeComments()
    }

    override fun onResume() {
        super.onResume()
        loadRecipes()
        loadEvents()
        loadNegativeComments()
    }

    private fun setupSearch() {
        etSearchRecipes.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                filterRecipes(s.toString())
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        etSearchEvents.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                filterEvents(s.toString())
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun setupExpandableSections() {
        setSectionState(tvRecipesHeader, layoutRecipesSection, false, "1. Управление на рецепти")
        setSectionState(tvEventsHeader, layoutEventsSection, false, "2. Управление на събития")
        setSectionState(tvCommentsHeader, layoutCommentsSection, false, "3. Управление на коментари")

        tvRecipesHeader.setOnClickListener {
            toggleSection(tvRecipesHeader, layoutRecipesSection, "1. Управление на рецепти")
        }

        tvEventsHeader.setOnClickListener {
            toggleSection(tvEventsHeader, layoutEventsSection, "2. Управление на събития")
        }

        tvCommentsHeader.setOnClickListener {
            toggleSection(tvCommentsHeader, layoutCommentsSection, "3. Управление на коментари")
        }
    }

    private fun toggleSection(header: TextView, section: LinearLayout, title: String) {
        val expanded = section.visibility == View.VISIBLE
        setSectionState(header, section, !expanded, title)
    }

    private fun setSectionState(
        header: TextView,
        section: LinearLayout,
        expanded: Boolean,
        title: String
    ) {
        section.visibility = if (expanded) View.VISIBLE else View.GONE
        header.text = if (expanded) "$title ▼" else "$title ▶"
    }

    private fun loadRecipes() {
        repository.loadRecipes { recipes ->
            allRecipes = recipes
            filterRecipes(etSearchRecipes.text.toString())
        }
    }

    private fun loadEvents() {
        repository.loadEvents { events ->
            allEvents = events
            filterEvents(etSearchEvents.text.toString())
        }
    }

    private fun filterRecipes(query: String) {
        val filtered = if (query.isBlank()) {
            allRecipes
        } else {
            allRecipes.filter { it.title.contains(query, ignoreCase = true) }
        }
        showRecipes(filtered)
    }

    private fun filterEvents(query: String) {
        val filtered = if (query.isBlank()) {
            allEvents
        } else {
            allEvents.filter { it.title.contains(query, ignoreCase = true) }
        }
        showEvents(filtered)
    }

    private fun loadNegativeComments() {
        repository.loadRecipes { recipes ->
            val allNegativeComments = mutableListOf<CommentModel>()
            var processed = 0

            if (recipes.isEmpty()) {
                showNegativeComments(emptyList())
                return@loadRecipes
            }

            recipes.forEach { recipe ->
                repository.loadRecipeComments(recipe.id) { comments ->
                    allNegativeComments.addAll(comments.filter { it.negative })
                    processed++

                    if (processed == recipes.size) {
                        showNegativeComments(allNegativeComments)
                    }
                }
            }
        }
    }

    private fun showRecipes(recipes: List<RecipeModel>) {
        layoutRecipesContainer.removeAllViews()
        visibleRecipeDeleteButton = null

        recipes.forEach { recipe ->
            val itemLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(20, 20, 20, 20)
                setBackgroundColor(Color.WHITE)
                isClickable = true
                isFocusable = true
            }

            val topRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val textContainer = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }

            val titleView = TextView(this).apply {
                text = recipe.title
                textSize = 18f
                setTypeface(null, Typeface.BOLD)
            }

            val regionView = TextView(this).apply {
                text = recipe.region
                textSize = 14f
            }

            val deleteButton = ImageButton(this).apply {
                setImageResource(android.R.drawable.ic_menu_delete)
                visibility = View.GONE
                setBackgroundColor(Color.TRANSPARENT)
                contentDescription = "Изтриване на рецепта"
            }

            textContainer.addView(titleView)
            textContainer.addView(regionView)

            topRow.addView(textContainer)
            topRow.addView(deleteButton)
            itemLayout.addView(topRow)

            itemLayout.setOnClickListener {
                val intent = Intent(this@AdminPanelActivity, AddRecipeActivity::class.java).apply {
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

            itemLayout.setOnLongClickListener {
                visibleRecipeDeleteButton?.visibility = View.GONE
                deleteButton.visibility = View.VISIBLE
                visibleRecipeDeleteButton = deleteButton
                true
            }

            deleteButton.setOnClickListener {
                showDeleteRecipeDialog(recipe)
            }

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.bottomMargin = 16
            itemLayout.layoutParams = params

            layoutRecipesContainer.addView(itemLayout)
        }
    }

    private fun showEvents(events: List<EventModel>) {
        layoutEventsContainer.removeAllViews()
        visibleEventDeleteButton = null

        events.forEach { event ->
            val itemLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(20, 20, 20, 20)
                setBackgroundColor(Color.WHITE)
                isClickable = true
                isFocusable = true
            }

            val topRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val textContainer = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }

            val titleView = TextView(this).apply {
                text = event.title
                textSize = 18f
                setTypeface(null, Typeface.BOLD)
            }

            val cityView = TextView(this).apply {
                text = "${event.city}, ${event.venue}"
                textSize = 14f
            }

            val ticketsView = TextView(this).apply {
                text = "Билети: ${event.availableTickets}"
                textSize = 14f
            }

            val deleteButton = ImageButton(this).apply {
                setImageResource(android.R.drawable.ic_menu_delete)
                visibility = View.GONE
                setBackgroundColor(Color.TRANSPARENT)
                contentDescription = "Изтриване на събитие"
            }

            textContainer.addView(titleView)
            textContainer.addView(cityView)
            textContainer.addView(ticketsView)

            topRow.addView(textContainer)
            topRow.addView(deleteButton)
            itemLayout.addView(topRow)

            itemLayout.setOnClickListener {
                val intent = Intent(this@AdminPanelActivity, AddEventActivity::class.java).apply {
                    putExtra("eventId", event.id)
                    putExtra("title", event.title)
                    putExtra("description", event.description)
                    putExtra("city", event.city)
                    putExtra("venue", event.venue)
                    putExtra("dateMillis", event.dateMillis)
                    putExtra("price", event.price)
                    putExtra("latitude", event.latitude)
                    putExtra("longitude", event.longitude)
                    putExtra("availableTickets", event.availableTickets)
                    putExtra("imageUrl", event.imageUrl)
                }
                startActivity(intent)
            }

            itemLayout.setOnLongClickListener {
                visibleEventDeleteButton?.visibility = View.GONE
                deleteButton.visibility = View.VISIBLE
                visibleEventDeleteButton = deleteButton
                true
            }

            deleteButton.setOnClickListener {
                showDeleteEventDialog(event)
            }

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.bottomMargin = 16
            itemLayout.layoutParams = params

            layoutEventsContainer.addView(itemLayout)
        }
    }

    private fun showNegativeComments(comments: List<CommentModel>) {
        layoutNegativeCommentsContainer.removeAllViews()
        visibleCommentDeleteButton = null

        if (comments.isEmpty()) {
            val emptyView = TextView(this).apply {
                text = "Няма налични негативни коментари."
                textSize = 16f
                setPadding(20, 20, 20, 20)
            }
            layoutNegativeCommentsContainer.addView(emptyView)
            return
        }

        comments.forEach { comment ->
            val itemLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(20, 20, 20, 20)
                setBackgroundColor(Color.WHITE)
                isClickable = true
                isFocusable = true
            }

            val topRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val textContainer = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }

            val userView = TextView(this).apply {
                text = comment.username
                textSize = 17f
                setTypeface(null, Typeface.BOLD)
            }

            val textView = TextView(this).apply {
                text = comment.text
                textSize = 14f
            }

            val deleteButton = ImageButton(this).apply {
                setImageResource(android.R.drawable.ic_menu_delete)
                visibility = View.GONE
                setBackgroundColor(Color.TRANSPARENT)
                contentDescription = "Изтриване на коментар"
            }

            textContainer.addView(userView)
            textContainer.addView(textView)

            topRow.addView(textContainer)
            topRow.addView(deleteButton)
            itemLayout.addView(topRow)

            itemLayout.setOnLongClickListener {
                visibleCommentDeleteButton?.visibility = View.GONE
                deleteButton.visibility = View.VISIBLE
                visibleCommentDeleteButton = deleteButton
                true
            }

            deleteButton.setOnClickListener {
                showDeleteCommentDialog(comment)
            }

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.bottomMargin = 16
            itemLayout.layoutParams = params

            layoutNegativeCommentsContainer.addView(itemLayout)
        }
    }

    private fun showDeleteRecipeDialog(recipe: RecipeModel) {
        AlertDialog.Builder(this)
            .setTitle("Потвърждение за изтриване")
            .setMessage("Сигурна ли си, че желаеш да изтриеш рецептата „${recipe.title}“?")
            .setPositiveButton("Изтрий") { _, _ ->
                repository.deleteRecipe(recipe.id) { success ->
                    showOperationResult(
                        success,
                        "Рецептата беше изтрита успешно.",
                        "Възникна проблем при изтриването на рецептата."
                    )
                    if (success) loadRecipes()
                }
            }
            .setNegativeButton("Отказ", null)
            .show()
    }

    private fun showDeleteEventDialog(event: EventModel) {
        AlertDialog.Builder(this)
            .setTitle("Потвърждение за изтриване")
            .setMessage("Сигурна ли си, че желаеш да изтриеш събитието „${event.title}“?")
            .setPositiveButton("Изтрий") { _, _ ->
                repository.deleteEvent(event.id) { success ->
                    showOperationResult(
                        success,
                        "Събитието беше изтрито успешно.",
                        "Възникна проблем при изтриването на събитието."
                    )
                    if (success) loadEvents()
                }
            }
            .setNegativeButton("Отказ", null)
            .show()
    }

    private fun showDeleteCommentDialog(comment: CommentModel) {
        AlertDialog.Builder(this)
            .setTitle("Потвърждение за изтриване")
            .setMessage("Сигурна ли си, че желаеш да изтриеш избрания негативен коментар?")
            .setPositiveButton("Изтрий") { _, _ ->
                repository.deleteComment(comment.recipeId, comment.id) { success ->
                    showOperationResult(
                        success,
                        "Коментарът беше изтрит успешно.",
                        "Възникна проблем при изтриването на коментара."
                    )
                    if (success) loadNegativeComments()
                }
            }
            .setNegativeButton("Отказ", null)
            .show()
    }

    private fun showOperationResult(
        success: Boolean,
        successMessage: String,
        errorMessage: String
    ) {
        Toast.makeText(
            this,
            if (success) successMessage else errorMessage,
            Toast.LENGTH_SHORT
        ).show()
    }
}