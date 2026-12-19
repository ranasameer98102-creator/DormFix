package com.example.dormfix

import android.os.Bundle
import android.util.Patterns
import androidx.appcompat.app.AppCompatActivity
import com.example.dormfix.data.User
import com.example.dormfix.data.UserRepository
import com.example.dormfix.databinding.ActivityRegisterBinding

class RegisterActivity : AppCompatActivity() {

    private lateinit var b: ActivityRegisterBinding
    private val repo = UserRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnRegister.setOnClickListener { register() }
    }

    private fun register() {
        val user = User(
            name = b.etName.text.toString().trim(),
            email = b.etEmail.text.toString().trim(),
            hostelBlock = b.etBlock.text.toString().trim(),
            roomNumber = b.etRoom.text.toString().trim(),
            phone = b.etPhone.text.toString().trim()
        )
        val password = b.etPassword.text.toString()

        val problem = when {
            user.name.isEmpty() -> "Enter your name"
            !Patterns.EMAIL_ADDRESS.matcher(user.email).matches() -> "Enter a valid email"
            password.length < 6 -> "Password needs at least 6 characters"
            user.hostelBlock.isEmpty() -> "Enter your hostel block"
            user.roomNumber.isEmpty() -> "Enter your room number"
            user.phone.length < 10 -> "Enter a valid phone number"
            else -> null
        }
        if (problem != null) {
            toast(problem)
            return
        }

        b.btnRegister.isEnabled = false
        repo.register(user, password) { error ->
            if (error == null) openHome("resident")
            else {
                b.btnRegister.isEnabled = true
                toast(error)
            }
        }
    }
}