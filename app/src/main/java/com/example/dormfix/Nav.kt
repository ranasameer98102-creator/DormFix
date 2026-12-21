package com.example.dormfix

import android.app.Activity
import android.content.Intent
import android.widget.Toast

fun Activity.toast(message: String?) =
    Toast.makeText(this, message ?: "Something went wrong", Toast.LENGTH_LONG).show()

// Opens a screen and clears the old screens
fun Activity.openFresh(target: Class<out Activity>) {
    startActivity(Intent(this, target).addFlags(
        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
}

// Chooses the screen by role
fun Activity.openHome(role: String) = openFresh(
    if (role == "caretaker") CaretakerHomeActivity::class.java
    else ResidentHomeActivity::class.java
)