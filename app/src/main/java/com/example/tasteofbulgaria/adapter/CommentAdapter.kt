package com.example.tasteofbulgaria.adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.LinearLayout
import android.widget.TextView
import com.example.tasteofbulgaria.R
import com.example.tasteofbulgaria.model.CommentModel
import com.google.android.material.card.MaterialCardView

class CommentAdapter(
    private val context: Context,
    private val items: List<CommentModel>
) : BaseAdapter() {

    override fun getCount(): Int = if (items.isEmpty()) 1 else items.size

    override fun getItem(position: Int): Any =
        if (items.isEmpty()) "empty" else items[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_comment, parent, false)

        val cardComment = view.findViewById<MaterialCardView>(R.id.cardComment)
        val layoutCommentContainer = view.findViewById<LinearLayout>(R.id.layoutCommentContainer)
        val tvCommentUsername = view.findViewById<TextView>(R.id.tvCommentUsername)
        val tvCommentText = view.findViewById<TextView>(R.id.tvCommentText)

        if (items.isEmpty()) {
            tvCommentUsername.text = "Коментари"
            tvCommentText.text = "Все още няма коментари."
            cardComment.setCardBackgroundColor(Color.parseColor("#FFFFFF"))
            layoutCommentContainer.setPadding(14, 14, 14, 14)
            return view
        }

        val comment = items[position]

        tvCommentUsername.text = comment.username
        tvCommentText.text = comment.text

        if (comment.adminReply) {
            cardComment.setCardBackgroundColor(Color.parseColor("#FFF4EA"))
            layoutCommentContainer.setPadding(42, 14, 14, 14)
        } else {
            cardComment.setCardBackgroundColor(Color.parseColor("#FFFFFF"))
            layoutCommentContainer.setPadding(14, 14, 14, 14)
        }

        return view
    }
}