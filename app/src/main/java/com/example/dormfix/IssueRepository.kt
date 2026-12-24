package com.example.dormfix

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.bumptech.glide.Glide
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.Blob
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import java.io.ByteArrayOutputStream

object IssueRepository {
    private const val USE_STORAGE = false // Door 1 = false, Door 2 = true

    private val issues get() = FirebaseFirestore.getInstance().collection("issues")

    // Call from a background thread
    fun compress(context: Context, uri: Uri): ByteArray {
        val size = if (USE_STORAGE) 1280 else 800
        val bitmap = Glide.with(context.applicationContext).asBitmap().load(uri)
            .centerInside().submit(size, size).get()
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, if (USE_STORAGE) 75 else 60, out)
        return out.toByteArray()
    }

    fun create(issue: Issue, bytes: ByteArray): Task<Void> {
        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        val doc = issues.document()
        val data = issue.copy(createdBy = uid)
        if (!USE_STORAGE) return doc.set(data.copy(photo = Blob.fromBytes(bytes)))

        val ref = FirebaseStorage.getInstance().reference.child("issues/$uid/${doc.id}.jpg")
        val meta = StorageMetadata.Builder().setContentType("image/jpeg").build()
        return ref.putBytes(bytes, meta)
            .continueWithTask { task ->
                task.exception?.let { throw it }
                ref.downloadUrl
            }
            .continueWithTask { task ->
                task.exception?.let { throw it }
                doc.set(data.copy(imageUrl = task.result.toString()))
            }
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