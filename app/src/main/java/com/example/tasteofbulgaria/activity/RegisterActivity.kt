package com.example.tasteofbulgaria.activity

import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.addTextChangedListener
import com.example.tasteofbulgaria.R
import com.example.tasteofbulgaria.entity.User
import com.example.tasteofbulgaria.entity.UserRole
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class RegisterActivity : AppCompatActivity() {

    private lateinit var mAuth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        mAuth = FirebaseAuth.getInstance()
        val database = FirebaseDatabase.getInstance()
        val usersRef = database.getReference("Users")


        val etFullName = findViewById<TextInputEditText>(R.id.etFullName)
        val etUsername = findViewById<TextInputEditText>(R.id.etUsername)
        val etEmail = findViewById<TextInputEditText>(R.id.etEmail)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val etConfirmPassword = findViewById<TextInputEditText>(R.id.etConfirmPassword)

        val tilFullName = findViewById<TextInputLayout>(R.id.tilFullName)
        val tilUsername = findViewById<TextInputLayout>(R.id.tilUsername)
        val tilEmail = findViewById<TextInputLayout>(R.id.tilEmail)
        val tilPassword = findViewById<TextInputLayout>(R.id.tilPassword)
        val tilConfirmPassword = findViewById<TextInputLayout>(R.id.tilConfirmPassword)

        val btnRegister = findViewById<Button>(R.id.btnRegisterUser)
        val mainView = findViewById<View>(R.id.main)


        ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            WindowInsetsCompat.CONSUMED
        }


        etEmail.addTextChangedListener {
            tilEmail.error = null
        }

        etUsername.addTextChangedListener {
            tilUsername.error = null
        }

        etFullName.addTextChangedListener {
            tilFullName.error = null
        }

        etConfirmPassword.addTextChangedListener {
            tilConfirmPassword.error = null
        }

        etPassword.addTextChangedListener {
            val pass = it.toString()

            tilPassword.error = null
            tilPassword.helperText = when {
                pass.isEmpty() -> null
                pass.length < 6 -> "Слаба парола"
                pass.length < 8 -> "Средна парола"
                else -> "Силна парола"
            }
        }


        btnRegister.setOnClickListener {

            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val confirmPass = etConfirmPassword.text.toString().trim()
            val username = etUsername.text.toString().trim()
            val fullName = etFullName.text.toString().trim()

            var isValid = true


            val names = fullName.split("\\s+".toRegex()).filter { it.isNotBlank() }
            if (names.size < 2) {
                tilFullName.error = "Въведете име и фамилия"
                isValid = false
            }


            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                tilEmail.error = "Невалиден имейл"
                isValid = false
            }


            val usernamePattern = "^[a-zA-Z0-9_]{3,15}$".toRegex()
            if (!usernamePattern.matches(username)) {
                tilUsername.error = "3-15 символа, без интервали"
                isValid = false
            }


            if (!isStrongPassword(password)) {
                tilPassword.error = "Паролата трябва да е минимум 8 символа, с главна буква, цифра и символ"
                isValid = false
            }


            if (password != confirmPass) {
                tilConfirmPassword.error = "Паролите не съвпадат"
                isValid = false
            }

            if (!isValid) {
                Snackbar.make(mainView, "Моля поправете грешките", Snackbar.LENGTH_SHORT).show()
                return@setOnClickListener
            }


            mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {

                        val uid = mAuth.currentUser?.uid ?: ""
                        val newUser = User(uid, username, fullName, email, UserRole.USER)

                        usersRef.child(uid).setValue(newUser)
                            .addOnCompleteListener { dbTask ->
                                if (dbTask.isSuccessful) {
                                    Toast.makeText(this, "Успешна регистрация!", Toast.LENGTH_LONG).show()
                                    finish()
                                } else {
                                    Snackbar.make(mainView, "Грешка при запис", Snackbar.LENGTH_LONG).show()
                                }
                            }

                    } else {
                        when (task.exception?.message) {
                            "The email address is already in use by another account." -> {
                                tilEmail.error = "Имейлът вече съществува"
                            }
                            else -> {
                                Snackbar.make(mainView, "Грешка при регистрация", Snackbar.LENGTH_LONG).show()
                            }
                        }
                    }
                }
        }
    }


    private fun isStrongPassword(password: String): Boolean {
        val pattern = "^(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9])(?=.*[@#$%^&+=!_]).{8,}$"
        return pattern.toRegex().matches(password)
    }
}