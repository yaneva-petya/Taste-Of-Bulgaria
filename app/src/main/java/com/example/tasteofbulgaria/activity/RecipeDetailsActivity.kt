package com.example.tasteofbulgaria.activity

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.tasteofbulgaria.R
import com.example.tasteofbulgaria.adapter.CommentAdapter
import com.example.tasteofbulgaria.model.CommentModel
import com.example.tasteofbulgaria.repository.FirebaseRepository
import com.example.tasteofbulgaria.util.SessionManager

class RecipeDetailsActivity : AppCompatActivity() {

    private lateinit var repository: FirebaseRepository
    private lateinit var sessionManager: SessionManager

    private lateinit var ivRecipeImage: ImageView
    private lateinit var tvRecipeTitle: TextView
    private lateinit var tvRecipeRegion: TextView
    private lateinit var tvRecipeHistory: TextView
    private lateinit var tvRecipeIngredients: TextView
    private lateinit var tvRecipeInstructions: TextView
    private lateinit var tvRecipeCustoms: TextView
    private lateinit var etComment: EditText
    private lateinit var btnSendComment: Button
    private lateinit var listComments: ListView
    private lateinit var tvReplyTarget: TextView
    private lateinit var etAdminReply: EditText
    private lateinit var btnSendAdminReply: Button

    private var recipeId: String = ""
    private var loadedComments: List<CommentModel> = emptyList()
    private var selectedPositiveComment: CommentModel? = null
    private var isAdmin: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recipe_details)

        repository = FirebaseRepository()
        sessionManager = SessionManager(this)
        isAdmin = sessionManager.getUserRole() == "ADMIN"

        ivRecipeImage = findViewById(R.id.ivRecipeImage)
        tvRecipeTitle = findViewById(R.id.tvRecipeTitle)
        tvRecipeRegion = findViewById(R.id.tvRecipeRegion)
        tvRecipeHistory = findViewById(R.id.tvRecipeHistory)
        tvRecipeIngredients = findViewById(R.id.tvRecipeIngredients)
        tvRecipeInstructions = findViewById(R.id.tvRecipeInstructions)
        tvRecipeCustoms = findViewById(R.id.tvRecipeCustoms)
        etComment = findViewById(R.id.etComment)
        btnSendComment = findViewById(R.id.btnSendComment)
        listComments = findViewById(R.id.listComments)
        tvReplyTarget = findViewById(R.id.tvReplyTarget)
        etAdminReply = findViewById(R.id.etAdminReply)
        btnSendAdminReply = findViewById(R.id.btnSendAdminReply)

        recipeId = intent.getStringExtra("recipeId") ?: ""
        val title = intent.getStringExtra("title") ?: ""
        val region = intent.getStringExtra("region") ?: ""
        val history = intent.getStringExtra("history") ?: ""
        val ingredients = intent.getStringExtra("ingredients") ?: ""
        val instructions = intent.getStringExtra("instructions") ?: ""
        val customs = intent.getStringExtra("customs") ?: ""
        val imageUrl = intent.getStringExtra("imageUrl") ?: ""

        tvRecipeTitle.text = if (title.isBlank()) "Без заглавие" else title
        tvRecipeRegion.text = if (region.isBlank()) "Неизвестен регион" else region
        tvRecipeHistory.text = if (history.isBlank()) "Няма налична история." else history
        tvRecipeIngredients.text = if (ingredients.isBlank()) "Няма налични съставки." else ingredients
        tvRecipeInstructions.text = if (instructions.isBlank()) "Няма налични инструкции." else instructions
        tvRecipeCustoms.text = if (customs.isBlank()) "Няма налична информация." else customs

        if (imageUrl.isNotBlank()) {
            Glide.with(this)
                .load(imageUrl)
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .into(ivRecipeImage)
        } else {
            ivRecipeImage.setImageResource(R.drawable.ic_launcher_foreground)
        }

        listComments.isFocusable = false
        listComments.isNestedScrollingEnabled = false

        if (isAdmin) {
            etComment.visibility = View.GONE
            btnSendComment.visibility = View.GONE
            tvReplyTarget.visibility = View.GONE
            etAdminReply.visibility = View.VISIBLE
            btnSendAdminReply.visibility = View.VISIBLE
        } else {
            etComment.visibility = View.VISIBLE
            btnSendComment.visibility = View.VISIBLE
            tvReplyTarget.visibility = View.GONE
            etAdminReply.visibility = View.GONE
            btnSendAdminReply.visibility = View.GONE
        }

        btnSendComment.setOnClickListener {
            publishComment()
        }

        btnSendAdminReply.setOnClickListener {
            publishAdminReply()
        }

        listComments.setOnItemClickListener { _, _, position, _ ->
            if (!isAdmin) return@setOnItemClickListener
            if (position !in loadedComments.indices) return@setOnItemClickListener

            val comment = loadedComments[position]

            if (canAdminReplyTo(comment)) {
                selectedPositiveComment = comment
                tvReplyTarget.visibility = View.VISIBLE
                tvReplyTarget.text = "Отговор до: ${comment.username}"
                etAdminReply.hint = "Отговор до „${comment.username}“"

                Toast.makeText(
                    this,
                    "Избран е коментар за отговор.",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Toast.makeText(
                    this,
                    "Администраторът може да отговаря само на потребителски коментари.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        loadComments()
    }

    private fun publishComment() {
        val commentText = etComment.text.toString().trim()
        val username = sessionManager.getUsername()

        if (recipeId.isBlank()) {
            Toast.makeText(this, "Липсва идентификатор на рецептата.", Toast.LENGTH_SHORT).show()
            return
        }

        if (commentText.isBlank()) {
            Toast.makeText(this, "Напиши коментар.", Toast.LENGTH_SHORT).show()
            return
        }

        repository.addComment(recipeId, username, commentText) { success ->
            runOnUiThread {
                if (success) {
                    Toast.makeText(
                        this,
                        "Коментарът беше публикуван успешно.",
                        Toast.LENGTH_SHORT
                    ).show()

                    etComment.setText("")
                    loadComments()
                } else {
                    Toast.makeText(
                        this,
                        "Възникна проблем при публикуването на коментара.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun publishAdminReply() {
        if (!isAdmin) return

        val parent = selectedPositiveComment
        val replyText = etAdminReply.text.toString().trim()

        if (recipeId.isBlank()) {
            Toast.makeText(this, "Липсва идентификатор на рецептата.", Toast.LENGTH_SHORT).show()
            return
        }

        if (parent == null) {
            Toast.makeText(
                this,
                "Избери коментар от списъка, за да отговориш.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (replyText.isBlank()) {
            Toast.makeText(this, "Напиши отговор.", Toast.LENGTH_SHORT).show()
            return
        }

        repository.addAdminReply(recipeId, parent.id, replyText) { success ->
            runOnUiThread {
                if (success) {
                    Toast.makeText(
                        this,
                        "Отговорът беше публикуван успешно.",
                        Toast.LENGTH_SHORT
                    ).show()

                    etAdminReply.setText("")
                    selectedPositiveComment = null
                    tvReplyTarget.visibility = View.GONE
                    loadComments()
                } else {
                    Toast.makeText(
                        this,
                        "Възникна проблем при публикуването на отговора.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun loadComments() {
        if (recipeId.isBlank()) {
            showComments(emptyList())
            return
        }

        repository.loadRecipeComments(recipeId) { comments ->
            runOnUiThread {
                loadedComments = buildOrderedComments(comments)
                showComments(loadedComments)
            }
        }
    }

    private fun buildOrderedComments(comments: List<CommentModel>): List<CommentModel> {
        val rootComments = comments
            .filter { it.parentCommentId.isBlank() }
            .sortedByDescending { it.createdAt }

        val repliesByParent = comments
            .filter { it.parentCommentId.isNotBlank() }
            .groupBy { it.parentCommentId }

        val ordered = mutableListOf<CommentModel>()

        rootComments.forEach { root ->
            ordered.add(root)

            val replies = repliesByParent[root.id].orEmpty()
                .sortedBy { it.createdAt }

            ordered.addAll(replies)
        }

        return ordered
    }

    private fun showComments(comments: List<CommentModel>) {
        listComments.adapter = CommentAdapter(
            context = this,
            items = comments
        )

        setListViewHeightBasedOnChildren(listComments)
    }

    private fun setListViewHeightBasedOnChildren(listView: ListView) {
        val adapter = listView.adapter ?: return
        var totalHeight = 0

        for (i in 0 until adapter.count) {
            val listItem = adapter.getView(i, null, listView)

            listItem.measure(
                View.MeasureSpec.makeMeasureSpec(listView.width, View.MeasureSpec.AT_MOST),
                View.MeasureSpec.UNSPECIFIED
            )

            totalHeight += listItem.measuredHeight
        }

        val params = listView.layoutParams
        params.height = totalHeight + (listView.dividerHeight * (adapter.count - 1).coerceAtLeast(0))
        listView.layoutParams = params
        listView.requestLayout()
    }

    private fun canAdminReplyTo(comment: CommentModel): Boolean {
        return !comment.adminReply &&
            comment.parentCommentId.isBlank() &&
            comment.username != "Вкусът на България"
    }
}