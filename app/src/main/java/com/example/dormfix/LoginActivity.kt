package com.example.dormfix

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.dormfix.data.UserRepository
import com.example.dormfix.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var b: ActivityLoginBinding
    private val repo = UserRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnLogin.setOnClickListener { login() }

        b.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        b.tvForgot.setOnClickListener {
            val email = b.etEmail.text.toString().trim()
            if (email.isEmpty()) toast("Type your email first")
            else repo.sendReset(email) { toast(it ?: "Reset email sent") }
        }

        if (repo.isLoggedIn()) route() // stay logged in
    }

    private fun login() {
        val email = b.etEmail.text.toString().trim()
        val password = b.etPassword.text.toString()

        if (email.isEmpty() || password.isEmpty()) {
            toast("Enter email and password")
            return
        }

        b.btnLogin.isEnabled = false
        repo.login(email, password) { error ->
            if (error == null) route()
            else {
                b.btnLogin.isEnabled = true
                toast(error)
            }
        }
    }

    private fun route() {
        b.btnLogin.isEnabled = false
        repo.getProfile { user, error ->
            if (user != null) openHome(user.role)
            else {
                repo.logout()
                b.btnLogin.isEnabled = true
                toast(error)
            }
        }
    }
}