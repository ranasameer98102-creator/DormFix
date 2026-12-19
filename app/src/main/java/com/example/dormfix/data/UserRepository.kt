package com.example.dormfix.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class UserRepository {
    private val auth = FirebaseAuth.getInstance()
    private val users = FirebaseFirestore.getInstance().collection("users")

    fun isLoggedIn() = auth.currentUser != null

    // done(null) means success, otherwise it gets the error message
    fun register(user: User, password: String, done: (String?) -> Unit) {
        auth.createUserWithEmailAndPassword(user.email, password)
            .addOnSuccessListener { result ->
                val account = result.user!!
                users.document(account.uid)
                    .set(user.copy(uid = account.uid, role = "resident"))
                    .addOnSuccessListener { done(null) }
                    .addOnFailureListener { e ->
                        account.delete() // avoid an account with no profile
                        done(e.message)
                    }
            }
            .addOnFailureListener { done(it.message) }
    }

    fun login(email: String, password: String, done: (String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { done(null) }
            .addOnFailureListener { done(it.message) }
    }

    fun getProfile(done: (User?, String?) -> Unit) {
        val uid = auth.currentUser?.uid ?: return done(null, "Not logged in")
        users.document(uid).get()
            .addOnSuccessListener { doc ->
                val user = doc.toObject(User::class.java)
                done(user, if (user == null) "Profile not found" else null)
            }
            .addOnFailureListener { done(null, it.message) }
    }

    fun updateProfile(
        name: String, block: String, room: String, phone: String,
        done: (String?) -> Unit
    ) {
        val uid = auth.currentUser?.uid ?: return done("Not logged in")
        val changes = mapOf(
            "name" to name, "hostelBlock" to block,
            "roomNumber" to room, "phone" to phone
        )
        users.document(uid).update(changes)
            .addOnSuccessListener { done(null) }
            .addOnFailureListener { done(it.message) }
    }

    fun sendReset(email: String, done: (String?) -> Unit) {
        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener { done(null) }
            .addOnFailureListener { done(it.message) }
    }

    fun logout() = auth.signOut()
}