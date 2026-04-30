package com.example.tasteofbulgaria.activity

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.lifecycle.lifecycleScope
import com.example.tasteofbulgaria.AppDatabase
import com.example.tasteofbulgaria.R
import com.example.tasteofbulgaria.util.SessionManager
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var appDatabase: AppDatabase

    private lateinit var btnProfileMenu: MaterialButton
    private lateinit var btnCartTop: MaterialButton
    private lateinit var btnMyTicketsTop: MaterialButton

    private lateinit var cardRecipes: CardView
    private lateinit var cardEvents: CardView
    private lateinit var cardFavorites: CardView
    private lateinit var cardAdmin: CardView

    private lateinit var tvWelcomeUser: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        sessionManager = SessionManager(this)
        appDatabase = AppDatabase.getInstance(this)

        btnProfileMenu = findViewById(R.id.btnProfileMenu)
        btnCartTop = findViewById(R.id.btnCartTop)
        btnMyTicketsTop = findViewById(R.id.btnMyTicketsTop)

        cardRecipes = findViewById(R.id.cardRecipes)
        cardEvents = findViewById(R.id.cardEvents)
        cardFavorites = findViewById(R.id.cardFavorites)
        cardAdmin = findViewById(R.id.cardAdmin)

        tvWelcomeUser = findViewById(R.id.tvWelcomeUser)

        setupUi()
        setupClicks()
    }

    override fun onResume() {
        super.onResume()
        refreshWelcomeMessage()
        updateCartIndicator()
    }

    private fun setupUi() {
        val isAdmin = sessionManager.getUserRole() == "ADMIN"

        refreshWelcomeMessage()

        if (isAdmin) {
            cardAdmin.visibility = View.VISIBLE
            cardFavorites.visibility = View.GONE
            btnCartTop.visibility = View.GONE
            btnMyTicketsTop.visibility = View.GONE
        } else {
            cardAdmin.visibility = View.GONE
            cardFavorites.visibility = View.VISIBLE
            btnCartTop.visibility = View.VISIBLE
            btnMyTicketsTop.visibility = View.VISIBLE
        }
    }

    private fun setupClicks() {
        cardRecipes.setOnClickListener {
            startActivity(Intent(this, RecipeListActivity::class.java))
        }

        cardEvents.setOnClickListener {
            startActivity(Intent(this, EventListActivity::class.java))
        }

        cardFavorites.setOnClickListener {
            if (sessionManager.getUserRole() != "ADMIN") {
                startActivity(Intent(this, FavoritesActivity::class.java))
            }
        }

        cardAdmin.setOnClickListener {
            startActivity(Intent(this, AdminPanelActivity::class.java))
        }

        btnCartTop.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        btnMyTicketsTop.setOnClickListener {
            startActivity(Intent(this, MyTicketsActivity::class.java))
        }

        btnProfileMenu.setOnClickListener {
            if (sessionManager.getUserRole() == "ADMIN") {
                showAdminProfileDialog()
            } else {
                showUserProfileDialog()
            }
        }
    }

    private fun refreshWelcomeMessage() {
        val username = sessionManager.getUsername()

        tvWelcomeUser.text =
            if (username.isBlank() || username == "Гост") {
                "Избери какво искаш да разгледаш днес."
            } else {
                "Здравей, $username! Избери какво искаш да разгледаш днес."
            }
    }

    private fun updateCartIndicator() {
        val isAdmin = sessionManager.getUserRole() == "ADMIN"
        if (isAdmin) return

        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        lifecycleScope.launch {
            val cartItems = withContext(Dispatchers.IO) {
                appDatabase.ticketCartDao().getCartItemsByUser(userId)
            }

            val totalItems = cartItems.sumOf { it.quantity }

            btnCartTop.text = if (totalItems > 0) {
                "🛒 ($totalItems)"
            } else {
                "🛒"
            }
        }
    }

    private fun showUserProfileDialog() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid.isNullOrBlank()) {
            Toast.makeText(this, "Няма активен потребител.", Toast.LENGTH_SHORT).show()
            return
        }

        FirebaseDatabase.getInstance()
            .getReference("Users")
            .child(uid)
            .get()
            .addOnSuccessListener { snapshot ->
                val fullName = snapshot.child("fullName").getValue(String::class.java).orEmpty()
                val username = snapshot.child("username").getValue(String::class.java).orEmpty()
                val email = snapshot.child("email").getValue(String::class.java).orEmpty()
                val role = snapshot.child("role").getValue(String::class.java).orEmpty()

                val dialogView = LayoutInflater.from(this)
                    .inflate(R.layout.dialog_user_profile, null, false)

                val tvProfileTitle = dialogView.findViewById<TextView>(R.id.tvProfileTitle)
                val etFullName = dialogView.findViewById<EditText>(R.id.etProfileFullName)
                val etUsername = dialogView.findViewById<EditText>(R.id.etProfileUsername)
                val etEmail = dialogView.findViewById<EditText>(R.id.etProfileEmail)
                val etRole = dialogView.findViewById<EditText>(R.id.etProfileRole)

                tvProfileTitle.text = "Моят профил"

                etFullName.setText(fullName)
                etUsername.setText(username)
                etEmail.setText(email)
                etRole.setText(if (role.isBlank()) "USER" else role)

                etFullName.isEnabled = false
                etUsername.isEnabled = false
                etEmail.isEnabled = false
                etRole.isEnabled = false

                val dialog = AlertDialog.Builder(this)
                    .setView(dialogView)
                    .setPositiveButton("Редактирай", null)
                    .setNeutralButton("Изход") { _, _ ->
                        FirebaseAuth.getInstance().signOut()
                        sessionManager.clear()
                        startActivity(Intent(this, MainActivity::class.java))
                        finishAffinity()
                    }
                    .setNegativeButton("Затвори", null)
                    .create()

                dialog.setOnShowListener {
                    val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    var isEditMode = false

                    positiveButton.setOnClickListener {
                        if (!isEditMode) {
                            isEditMode = true
                            etFullName.isEnabled = true
                            etUsername.isEnabled = true
                            etFullName.requestFocus()
                            positiveButton.text = "Запази"
                        } else {
                            val newFullName = etFullName.text.toString().trim()
                            val newUsername = etUsername.text.toString().trim()

                            var hasError = false

                            val names = newFullName.split("\\s+".toRegex()).filter { it.isNotBlank() }
                            if (names.size < 2) {
                                etFullName.error = "Въведете име и фамилия"
                                hasError = true
                            }

                            val usernamePattern = "^[a-zA-Z0-9_]{3,15}$".toRegex()
                            if (!usernamePattern.matches(newUsername)) {
                                etUsername.error = "3-15 символа, без интервали"
                                hasError = true
                            }

                            if (hasError) return@setOnClickListener

                            val updates = mapOf(
                                "fullName" to newFullName,
                                "username" to newUsername
                            )

                            FirebaseDatabase.getInstance()
                                .getReference("Users")
                                .child(uid)
                                .updateChildren(updates)
                                .addOnSuccessListener {
                                    sessionManager.saveUsername(newUsername)
                                    refreshWelcomeMessage()

                                    etFullName.isEnabled = false
                                    etUsername.isEnabled = false
                                    positiveButton.text = "Редактирай"
                                    isEditMode = false

                                    Toast.makeText(
                                        this,
                                        "Профилът е обновен успешно.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                .addOnFailureListener {
                                    Toast.makeText(
                                        this,
                                        "Грешка при запис на промените.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                        }
                    }
                }

                dialog.show()
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Грешка при зареждане на профила.",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun showAdminProfileDialog() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid.isNullOrBlank()) {
            Toast.makeText(this, "Няма активен потребител.", Toast.LENGTH_SHORT).show()
            return
        }

        FirebaseDatabase.getInstance()
            .getReference("Users")
            .child(uid)
            .get()
            .addOnSuccessListener { snapshot ->
                val fullName = snapshot.child("fullName").getValue(String::class.java).orEmpty()
                val username = snapshot.child("username").getValue(String::class.java).orEmpty()
                val email = snapshot.child("email").getValue(String::class.java).orEmpty()

                val message = buildString {
                    append("Администратор")
                    append("\n\nИме и фамилия: ")
                    append(if (fullName.isBlank()) "Няма данни" else fullName)
                    append("\n\nПотребителско име: ")
                    append(if (username.isBlank()) "Няма данни" else username)
                    append("\n\nИмейл: ")
                    append(if (email.isBlank()) "Няма данни" else email)
                }

                AlertDialog.Builder(this)
                    .setTitle("Профил")
                    .setMessage(message)
                    .setPositiveButton("OK", null)
                    .setNeutralButton("Изход") { _, _ ->
                        FirebaseAuth.getInstance().signOut()
                        sessionManager.clear()
                        startActivity(Intent(this, MainActivity::class.java))
                        finishAffinity()
                    }
                    .show()
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Грешка при зареждане на профила.",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}