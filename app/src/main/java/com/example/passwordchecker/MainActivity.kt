package com.example.passwordchecker // Pastikan ini sesuai dengan nama package-mu

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import java.security.SecureRandom

class MainActivity : AppCompatActivity() {

    // Fungsi utama yang dijalankan saat layar aplikasi dibuat
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val passwordInput = findViewById<EditText>(R.id.passwordInput)
        val generatePasswordButton = findViewById<Button>(R.id.generatePasswordButton)

        passwordInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                analyzePassword(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        generatePasswordButton.setOnClickListener {
            val strongPassword = generateStrongPassword()
            passwordInput.setText(strongPassword)
        }

        // Atur tampilan awal saat aplikasi pertama kali dibuka
        analyzePassword("")
    }

    // Fungsi untuk menganalisis kekuatan password
    private fun analyzePassword(password: String) {
        // Jika password kosong, langsung atur UI ke kondisi awal dan selesai
        if (password.isEmpty()) {
            updateUi(-1, emptyList()) // Gunakan skor -1 sebagai penanda kondisi kosong
            return
        }

        var score = 0
        val suggestions = mutableListOf<String>()

        if (password.length >= 8) score++ else suggestions.add("Gunakan minimal 8 karakter.")
        if (password.matches(Regex(".*[A-Z].*"))) score++ else suggestions.add("Gunakan setidaknya satu huruf besar (A-Z).")
        if (password.matches(Regex(".*[a-z].*"))) score++ else suggestions.add("Gunakan setidaknya satu huruf kecil (a-z).")
        if (password.matches(Regex(".*[0-9].*"))) score++ else suggestions.add("Gunakan setidaknya satu angka (0-9).")
        if (password.matches(Regex(".*[!@#\$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*"))) score++ else suggestions.add("Gunakan setidaknya satu simbol (!, @, #, dll).")

        updateUi(score, suggestions)
    }

    // Fungsi untuk memperbarui tampilan (UI)
    private fun updateUi(score: Int, suggestions: List<String>) {
        val strengthLevelText = findViewById<TextView>(R.id.strengthLevelText)
        val strengthProgressBar = findViewById<ProgressBar>(R.id.strengthProgressBar)
        val suggestionsText = findViewById<TextView>(R.id.suggestionsText)

        // Jika skor -1 (penanda kosong), atur ulang UI
        if (score == -1) {
            strengthLevelText.text = ""
            suggestionsText.text = ""
            strengthProgressBar.progress = 0
            return
        }

        var strengthText: String
        var progressColorId: Int
        var progressValue: Int

        when (score) {
            0, 1, 2 -> {
                strengthText = "Lemah"
                progressColorId = android.R.color.holo_red_dark
                progressValue = (score + 1) * 15
            }
            3 -> {
                strengthText = "Sedang"
                progressColorId = android.R.color.holo_orange_dark
                progressValue = 50
            }
            4 -> {
                strengthText = "Kuat"
                progressColorId = android.R.color.holo_blue_dark
                progressValue = 75
            }
            else -> { // skor 5
                strengthText = "Sangat Kuat"
                progressColorId = android.R.color.holo_green_dark
                progressValue = 100
            }
        }

        val progressColor = ContextCompat.getColor(this, progressColorId)
        strengthLevelText.text = "Kekuatan: $strengthText"
        strengthLevelText.setTextColor(progressColor)
        strengthProgressBar.progress = progressValue
        strengthProgressBar.progressTintList = ContextCompat.getColorStateList(this, progressColorId)

        if (suggestions.isEmpty() && score == 5) {
            suggestionsText.text = "Saran: Password Anda sudah sangat kuat! 👍"
        } else {
            suggestionsText.text = "Saran:\n- " + suggestions.joinToString("\n- ")
        }
    }

    // Fungsi untuk membuat password acak yang kuat
    private fun generateStrongPassword(length: Int = 12): String {
        val lowercase = "abcdefghijklmnopqrstuvwxyz"
        val uppercase = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
        val numbers = "0123456789"
        val symbols = "!@#\$%^&*()_+-=[]{};':\"\\|,.<>/?"
        val allChars = lowercase + uppercase + numbers + symbols
        val random = SecureRandom()
        val password = StringBuilder()

        password.append(lowercase[random.nextInt(lowercase.length)])
        password.append(uppercase[random.nextInt(uppercase.length)])
        password.append(numbers[random.nextInt(numbers.length)])
        password.append(symbols[random.nextInt(symbols.length)])

        for (i in 4 until length) {
            password.append(allChars[random.nextInt(allChars.length)])
        }
        return password.toString().toList().shuffled().joinToString("")
    }
}