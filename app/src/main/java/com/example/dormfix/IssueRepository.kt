package com.example.dormfix

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.bumptech.glide.Glide
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.Blob
import com.google.firebase.firestore.FirebaseFirestore
import java.io.ByteArrayOutputStream

object IssueRepository {
    private val issues get() = FirebaseFirestore.getInstance().collection("issues")

    // Call from a background thread
    fun compress(context: Context, uri: Uri): ByteArray {
        val bitmap = Glide.with(context.applicationContext).asBitmap().load(uri)
            .centerInside().submit(800, 800).get()
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 60, out)
        return out.toByteArray()
    }

    fun create(issue: Issue, bytes: ByteArray): Task<Void> {
        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        val data = issue.copy(createdBy = uid, photo = Blob.fromBytes(bytes))
        return issues.document().set(data)
    }

    fun meToo(issueId: String): Task<Void?> {
        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        val db = FirebaseFirestore.getInstance()
        val doc = issues.document(issueId)
        return db.runTransaction<Void?> { tx ->
            val issue = tx.get(doc).toObject(Issue::class.java)
            if (issue != null && uid !in issue.upvotedBy) {
                tx.update(doc, mapOf(
                    "upvotedBy" to issue.upvotedBy + uid,
                    "upvoteCount" to issue.upvoteCount + 1
                ))
            }
            null
        }
    }
}