package com.example.dormfix

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.dormfix.data.UserRepository
import com.example.dormfix.databinding.ActivityResidentHomeBinding

class ResidentHomeActivity : AppCompatActivity() {
    private lateinit var b: ActivityResidentHomeBinding
    private val repo = UserRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityResidentHomeBinding.inflate(layoutInflater)
        setContentView(b.root)
        startActivity(Intent(this, ReportIssueActivity::class.java)) // test line, remove on Day 4

        b.btnProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
        b.btnLogout.setOnClickListener {
            repo.logout()
            openFresh(LoginActivity::class.java)
        }
    }

    override fun onResume() {
        super.onResume()
        repo.getProfile { user, _ ->
            if (user != null) b.tvWelcome.text = "Welcome, ${user.name}"
        }
    }
}