package com.example.tasteofbulgaria.activity

import android.Manifest
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.tasteofbulgaria.AppDatabase
import com.example.tasteofbulgaria.R
import com.example.tasteofbulgaria.entity.PurchasedTicket
import com.example.tasteofbulgaria.entity.TicketCartItem
import com.example.tasteofbulgaria.model.EventModel
import com.example.tasteofbulgaria.repository.FirebaseRepository
import com.example.tasteofbulgaria.util.NotificationHelper
import com.google.android.material.card.MaterialCardView
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale
import kotlin.coroutines.resume

class PaymentActivity : AppCompatActivity() {

    private lateinit var appDatabase: AppDatabase
    private lateinit var repository: FirebaseRepository

    private lateinit var tvPaymentTotal: TextView
    private lateinit var etCardHolder: EditText
    private lateinit var etCardNumber: EditText
    private lateinit var etCardExpiry: EditText
    private lateinit var etCardCvv: EditText
    private lateinit var btnFinishPayment: Button

    private lateinit var successOverlay: View
    private lateinit var successCard: MaterialCardView
    private lateinit var tvSuccessIcon: TextView

    private var cartItems: List<TicketCartItem> = emptyList()

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!granted) {
                Toast.makeText(
                    this,
                    "Известието няма да бъде показано, защото разрешението не е дадено.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment)

        appDatabase = AppDatabase.getInstance(this)
        repository = FirebaseRepository()

        tvPaymentTotal = findViewById(R.id.tvPaymentTotal)
        etCardHolder = findViewById(R.id.etCardHolder)
        etCardNumber = findViewById(R.id.etCardNumber)
        etCardExpiry = findViewById(R.id.etCardExpiry)
        etCardCvv = findViewById(R.id.etCardCvv)
        btnFinishPayment = findViewById(R.id.btnFinishPayment)

        successOverlay = findViewById(R.id.successOverlay)
        successCard = findViewById(R.id.successCard)
        tvSuccessIcon = findViewById(R.id.tvSuccessIcon)

        askNotificationPermissionIfNeeded()
        loadCart()

        btnFinishPayment.setOnClickListener {
            val cardHolder = etCardHolder.text.toString().trim()
            val cardNumber = etCardNumber.text.toString().trim().replace(" ", "")
            val expiry = etCardExpiry.text.toString().trim()
            val cvv = etCardCvv.text.toString().trim()

            val validationError = validatePaymentFields(cardHolder, cardNumber, expiry, cvv)
            if (validationError != null) {
                Toast.makeText(this, validationError, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (cartItems.isEmpty()) {
                Toast.makeText(this, "Количката е празна.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            animatePayButton()
            btnFinishPayment.isEnabled = false
            processPayment()
        }
    }

    private fun askNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun loadCart() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId.isNullOrBlank()) {
            cartItems = emptyList()
            updateTotal()
            return
        }

        lifecycleScope.launch {
            cartItems = withContext(Dispatchers.IO) {
                appDatabase.ticketCartDao().getCartItemsByUser(userId)
            }
            updateTotal()
        }
    }

    private fun updateTotal() {
        val total = cartItems.sumOf { it.pricePerTicket * it.quantity }
        tvPaymentTotal.text = String.format(Locale.getDefault(), "Обща сума: %.2f €", total)
    }

    private fun validatePaymentFields(
        cardHolder: String,
        cardNumber: String,
        expiry: String,
        cvv: String
    ): String? {
        if (cardHolder.isBlank()) {
            return "Моля, въведете име на картодържател."
        }

        if (!cardHolder.matches(Regex("^[A-Za-zА-Яа-я\\s]{3,}$"))) {
            return "Името на картодържателя е невалидно."
        }

        if (!cardNumber.matches(Regex("^\\d{16}$"))) {
            return "Номерът на картата трябва да съдържа 16 цифри."
        }

        if (!expiry.matches(Regex("^(0[1-9]|1[0-2])/[0-9]{2}$"))) {
            return "Валидността трябва да е във формат MM/YY."
        }

        if (!isExpiryValid(expiry)) {
            return "Картата е с изтекла валидност."
        }

        if (!cvv.matches(Regex("^\\d{3}$"))) {
            return "CVV кодът трябва да съдържа 3 цифри."
        }

        return null
    }

    private fun isExpiryValid(expiry: String): Boolean {
        val parts = expiry.split("/")
        if (parts.size != 2) return false

        val month = parts[0].toIntOrNull() ?: return false
        val year = parts[1].toIntOrNull() ?: return false

        val now = Calendar.getInstance()
        val currentYear = now.get(Calendar.YEAR) % 100
        val currentMonth = now.get(Calendar.MONTH) + 1

        return year > currentYear || (year == currentYear && month >= currentMonth)
    }

    private fun processPayment() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId.isNullOrBlank()) {
            Toast.makeText(this, "Няма активен потребител.", Toast.LENGTH_SHORT).show()
            btnFinishPayment.isEnabled = true
            return
        }

        lifecycleScope.launch {
            for (item in cartItems) {
                val event = EventModel(
                    id = item.eventId,
                    title = item.eventTitle,
                    description = "",
                    city = item.city,
                    venue = item.venue,
                    dateMillis = item.dateMillis,
                    price = item.pricePerTicket,
                    latitude = 0.0,
                    longitude = 0.0,
                    availableTickets = item.availableTickets,
                    imageUrl = item.imageUrl
                )

                val result = buyTicketSuspend(event, item.quantity)
                if (!result.success) {
                    Toast.makeText(
                        this@PaymentActivity,
                        result.message,
                        Toast.LENGTH_SHORT
                    ).show()
                    btnFinishPayment.isEnabled = true
                    return@launch
                }

                val purchased = PurchasedTicket(
                    "${userId}_${item.eventId}_${System.currentTimeMillis()}",
                    userId,
                    item.eventId,
                    item.eventTitle,
                    item.city,
                    item.venue,
                    item.dateMillis,
                    item.quantity,
                    item.pricePerTicket * item.quantity,
                    System.currentTimeMillis(),
                    item.imageUrl
                )

                withContext(Dispatchers.IO) {
                    appDatabase.purchasedTicketDao().insert(purchased)
                }
            }

            withContext(Dispatchers.IO) {
                appDatabase.ticketCartDao().clearCartByUser(userId)
            }

            NotificationHelper.showPurchaseSuccessNotification(
                this@PaymentActivity,
                "Покупката е успешна",
                "Вашите билети бяха закупени успешно."
            )

            showSuccessAnimationAndNavigate()
        }
    }

    private suspend fun buyTicketSuspend(event: EventModel, quantity: Int): BuyResult {
        return suspendCancellableCoroutine { continuation ->
            repository.buyTicket(event, quantity) { success, message, _ ->
                continuation.resume(BuyResult(success, message))
            }
        }
    }

    private fun animatePayButton() {
        val scaleXDown = ObjectAnimator.ofFloat(btnFinishPayment, View.SCALE_X, 1f, 0.96f)
        val scaleYDown = ObjectAnimator.ofFloat(btnFinishPayment, View.SCALE_Y, 1f, 0.96f)
        val scaleXUp = ObjectAnimator.ofFloat(btnFinishPayment, View.SCALE_X, 0.96f, 1f)
        val scaleYUp = ObjectAnimator.ofFloat(btnFinishPayment, View.SCALE_Y, 0.96f, 1f)

        scaleXDown.duration = 90
        scaleYDown.duration = 90
        scaleXUp.duration = 120
        scaleYUp.duration = 120

        AnimatorSet().apply {
            play(scaleXDown).with(scaleYDown)
            play(scaleXUp).with(scaleYUp).after(scaleXDown)
            start()
        }
    }

    private fun showSuccessAnimationAndNavigate() {
        successOverlay.visibility = View.VISIBLE
        successOverlay.alpha = 0f
        successCard.scaleX = 0.75f
        successCard.scaleY = 0.75f
        successCard.alpha = 0f
        tvSuccessIcon.scaleX = 0.3f
        tvSuccessIcon.scaleY = 0.3f
        tvSuccessIcon.rotation = -20f

        successOverlay.animate()
            .alpha(1f)
            .setDuration(180)
            .start()

        val cardScaleX = ObjectAnimator.ofFloat(successCard, View.SCALE_X, 0.75f, 1f)
        val cardScaleY = ObjectAnimator.ofFloat(successCard, View.SCALE_Y, 0.75f, 1f)
        val cardAlpha = ObjectAnimator.ofFloat(successCard, View.ALPHA, 0f, 1f)
        val iconScaleX = ObjectAnimator.ofFloat(tvSuccessIcon, View.SCALE_X, 0.3f, 1.15f, 1f)
        val iconScaleY = ObjectAnimator.ofFloat(tvSuccessIcon, View.SCALE_Y, 0.3f, 1.15f, 1f)
        val iconRotation = ObjectAnimator.ofFloat(tvSuccessIcon, View.ROTATION, -20f, 0f)

        AnimatorSet().apply {
            playTogether(cardScaleX, cardScaleY, cardAlpha, iconScaleX, iconScaleY, iconRotation)
            duration = 550
            interpolator = OvershootInterpolator(1.2f)
            start()
        }

        successOverlay.postDelayed({
            startActivity(Intent(this@PaymentActivity, MyTicketsActivity::class.java))
            finishAffinity()
        }, 1500)
    }

    data class BuyResult(
        val success: Boolean,
        val message: String
    )
}