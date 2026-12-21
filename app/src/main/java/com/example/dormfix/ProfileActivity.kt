package com.example.dormfix

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.dormfix.data.UserRepository
import com.example.dormfix.databinding.ActivityProfileBinding

class ProfileActivity : AppCompatActivity() {
    private lateinit var b: ActivityProfileBinding
    private val repo = UserRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnSave.isEnabled = false
        repo.getProfile { user, error ->
            if (user == null) {
                toast(error)
                return@getProfile
            }
            b.tvInfo.text = "${user.email} (${user.role})"
            b.etName.setText(user.name)
            b.etBlock.setText(user.hostelBlock)
            b.etRoom.setText(user.roomNumber)
            b.etPhone.setText(user.phone)
            b.btnSave.isEnabled = true
        }

        b.btnSave.setOnClickListener {
            val name = b.etName.text.toString().trim()
            if (name.isEmpty()) {
                toast("Name cannot be empty")
                return@setOnClickListener
            }
            repo.updateProfile(
                name,
                b.etBlock.text.toString().trim(),
                b.etRoom.text.toString().trim(),
                b.etPhone.text.toString().trim()
            ) { toast(it ?: "Profile saved") }
        }
    }
}