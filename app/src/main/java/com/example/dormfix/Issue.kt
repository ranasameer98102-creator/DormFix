package com.example.dormfix

import com.google.firebase.firestore.Blob
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Issue(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val block: String = "",
    val category: String = "",
    val imageUrl: String = "",
    val photo: Blob? = null,
    val status: String = "Pending",
    val createdBy: String = "",
    @ServerTimestamp val timestamp: Date? = null,
    val upvotedBy: List<String> = emptyList(),
    val upvoteCount: Int = 0,
    val residentConfirmed: Boolean = false
)