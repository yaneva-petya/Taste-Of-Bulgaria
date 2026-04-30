package com.example.tasteofbulgaria.model

data class CommentModel(
    var id: String = "",
    var recipeId: String = "",
    var userId: String = "",
    var username: String = "",
    var text: String = "",
    var createdAt: Long = 0L,
    var negative: Boolean = false,
    var parentCommentId: String = "",
    var adminReply: Boolean = false
)