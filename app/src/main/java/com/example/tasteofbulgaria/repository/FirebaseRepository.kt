package com.example.tasteofbulgaria.repository

import android.util.Log
import com.example.tasteofbulgaria.model.CommentModel
import com.example.tasteofbulgaria.model.EventModel
import com.example.tasteofbulgaria.model.RecipeModel
import com.example.tasteofbulgaria.model.TicketModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.MutableData
import com.google.firebase.database.Transaction
import com.google.firebase.database.ValueEventListener

class FirebaseRepository {

    private val db = FirebaseDatabase.getInstance(
        "https://taste-of-bulgaria-a6c6e-default-rtdb.europe-west1.firebasedatabase.app/"
    )
    private val auth = FirebaseAuth.getInstance()

    fun loadRecipes(onResult: (List<RecipeModel>) -> Unit) {
        db.getReference("recipes")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<RecipeModel>()
                    for (child in snapshot.children) {
                        val recipe = child.getValue(RecipeModel::class.java)
                        if (recipe != null) {
                            list.add(recipe)
                        }
                    }
                    onResult(list)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("FirebaseRepository", "loadRecipes cancelled: ${error.message}")
                    onResult(emptyList())
                }
            })
    }

    fun createOrUpdateRecipe(recipe: RecipeModel, onDone: (Boolean) -> Unit) {
        val recipeId = if (recipe.id.isBlank()) {
            db.getReference("recipes").push().key ?: ""
        } else {
            recipe.id
        }

        recipe.id = recipeId

        db.getReference("recipes")
            .child(recipeId)
            .setValue(recipe)
            .addOnSuccessListener { onDone(true) }
            .addOnFailureListener { onDone(false) }
    }

    fun deleteRecipe(recipeId: String, onDone: (Boolean) -> Unit) {
        db.getReference("recipes")
            .child(recipeId)
            .removeValue()
            .addOnSuccessListener { onDone(true) }
            .addOnFailureListener { onDone(false) }
    }

    fun loadRecipeComments(recipeId: String, onResult: (List<CommentModel>) -> Unit) {
        db.getReference("comments")
            .child(recipeId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<CommentModel>()
                    for (child in snapshot.children) {
                        val comment = child.getValue(CommentModel::class.java)
                        if (comment != null) {
                            list.add(comment)
                        }
                    }
                    onResult(list.sortedBy { it.createdAt })
                }

                override fun onCancelled(error: DatabaseError) {
                    onResult(emptyList())
                }
            })
    }

    fun addComment(recipeId: String, username: String, text: String, onDone: (Boolean) -> Unit) {
        val uid = auth.currentUser?.uid ?: run {
            onDone(false)
            return
        }

        val ref = db.getReference("comments").child(recipeId).push()
        val negative = containsNegativeWords(text)

        val comment = CommentModel(
            id = ref.key ?: "",
            recipeId = recipeId,
            userId = uid,
            username = username,
            text = text,
            createdAt = System.currentTimeMillis(),
            negative = negative,
            parentCommentId = "",
            adminReply = false
        )

        ref.setValue(comment)
            .addOnSuccessListener { onDone(true) }
            .addOnFailureListener { onDone(false) }
    }

    fun addAdminReply(
        recipeId: String,
        parentCommentId: String,
        text: String,
        onDone: (Boolean) -> Unit
    ) {
        val uid = auth.currentUser?.uid ?: run {
            onDone(false)
            return
        }

        val ref = db.getReference("comments").child(recipeId).push()

        val reply = CommentModel(
            id = ref.key ?: "",
            recipeId = recipeId,
            userId = uid,
            username = "Вкусът на България",
            text = text,
            createdAt = System.currentTimeMillis(),
            negative = false,
            parentCommentId = parentCommentId,
            adminReply = true
        )

        ref.setValue(reply)
            .addOnSuccessListener { onDone(true) }
            .addOnFailureListener { onDone(false) }
    }

    fun deleteComment(recipeId: String, commentId: String, onDone: (Boolean) -> Unit) {
        db.getReference("comments")
            .child(recipeId)
            .child(commentId)
            .removeValue()
            .addOnSuccessListener { onDone(true) }
            .addOnFailureListener { onDone(false) }
    }

    fun loadEvents(onResult: (List<EventModel>) -> Unit) {
        db.getReference("events")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<EventModel>()
                    for (child in snapshot.children) {
                        val event = child.getValue(EventModel::class.java)
                        if (event != null) {
                            list.add(event)
                        }
                    }
                    onResult(list.sortedBy { it.dateMillis })
                }

                override fun onCancelled(error: DatabaseError) {
                    onResult(emptyList())
                }
            })
    }

    fun createOrUpdateEvent(event: EventModel, onDone: (Boolean) -> Unit) {
        val eventId = if (event.id.isBlank()) {
            db.getReference("events").push().key ?: ""
        } else {
            event.id
        }

        event.id = eventId

        db.getReference("events")
            .child(eventId)
            .setValue(event)
            .addOnSuccessListener { onDone(true) }
            .addOnFailureListener { onDone(false) }
    }

    fun deleteEvent(eventId: String, onDone: (Boolean) -> Unit) {
        db.getReference("events")
            .child(eventId)
            .removeValue()
            .addOnSuccessListener { onDone(true) }
            .addOnFailureListener { onDone(false) }
    }

    fun buyTicket(event: EventModel, quantity: Int, onDone: (Boolean, String, Int?) -> Unit) {
        val uid = auth.currentUser?.uid ?: run {
            onDone(false, "Няма логнат потребител.", null)
            return
        }

        if (quantity <= 0) {
            onDone(false, "Невалиден брой билети.", null)
            return
        }

        if (event.availableTickets < quantity) {
            onDone(false, "Няма достатъчно налични билети.", null)
            return
        }

        val eventRef = db.getReference("events").child(event.id)

        eventRef.runTransaction(object : Transaction.Handler {
            override fun doTransaction(currentData: MutableData): Transaction.Result {
                val currentEvent = currentData.getValue(EventModel::class.java)
                    ?: return Transaction.abort()

                if (currentEvent.availableTickets < quantity) {
                    return Transaction.abort()
                }

                currentEvent.availableTickets -= quantity
                currentData.value = currentEvent
                return Transaction.success(currentData)
            }

            override fun onComplete(
                error: DatabaseError?,
                committed: Boolean,
                currentData: DataSnapshot?
            ) {
                if (error != null || !committed) {
                    onDone(false, "Покупката не беше успешна.", null)
                    return
                }

                val updatedEvent = currentData?.getValue(EventModel::class.java)
                val remainingTickets = updatedEvent?.availableTickets

                val ticketRef = db.getReference("tickets").child(uid).push()
                val ticket = TicketModel(
                    id = ticketRef.key ?: "",
                    eventId = event.id,
                    userId = uid,
                    eventTitle = event.title,
                    quantity = quantity,
                    totalPrice = event.price * quantity,
                    purchasedAt = System.currentTimeMillis()
                )

                ticketRef.setValue(ticket)
                    .addOnSuccessListener {
                        onDone(true, "Билетът беше закупен успешно.", remainingTickets)
                    }
                    .addOnFailureListener {
                        onDone(false, "Билетът не можа да бъде записан.", remainingTickets)
                    }
            }
        })
    }

    private fun containsNegativeWords(text: String): Boolean {
        val lowered = text.lowercase()
        val negativeWords = listOf(
            "лошо",
            "ужасно",
            "отвратително",
            "гадно",
            "не ми хареса",
            "разочарован",
            "разочарована",
            "скъпо",
            "безвкусно",
            "зле"
        )
        return negativeWords.any { lowered.contains(it) }
    }
}