package com.example.tasteofbulgaria.activity

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.tasteofbulgaria.R
import com.example.tasteofbulgaria.util.SessionManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()
        sessionManager = SessionManager(this)

        val etEmail = findViewById<TextInputEditText>(R.id.etEmail)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val btnContinue = findViewById<MaterialButton>(R.id.btnContinue)
        val tvRegister = findViewById<TextView>(R.id.tvRegister)

        // Ако вече има логнат потребител, директно към Home
       auth.currentUser?.let {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
            return
        }

        btnContinue.setOnClickListener {
            val email = etEmail.text?.toString()?.trim().orEmpty()
            val password = etPassword.text?.toString()?.trim().orEmpty()

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.error = "Невалиден имейл"
                return@setOnClickListener
            }

            if (password.length < 6) {
                etPassword.error = "Паролата трябва да е поне 6 символа"
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener {
                    val uid = auth.currentUser?.uid
                    if (uid == null) {
                        Toast.makeText(this, "Грешка при вход", Toast.LENGTH_SHORT).show()
                        return@addOnSuccessListener
                    }

                    FirebaseDatabase.getInstance()
                        .getReference("Users")
                        .child(uid)
                        .get()
                        .addOnSuccessListener { snapshot ->
                            val username =
                                snapshot.child("username").getValue(String::class.java) ?: "Потребител"
                            val role =
                                snapshot.child("role").getValue(String::class.java) ?: "USER"

                            sessionManager.saveUsername(username)
                            sessionManager.saveUserRole(role)

                            Toast.makeText(this, "Успешен вход", Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this, HomeActivity::class.java))
                            finish()
                        }
                        .addOnFailureListener {
                            Toast.makeText(
                                this,
                                "Грешка при зареждане на потребителските данни",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Грешен имейл или парола", Toast.LENGTH_SHORT).show()
                }
        }

        tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}