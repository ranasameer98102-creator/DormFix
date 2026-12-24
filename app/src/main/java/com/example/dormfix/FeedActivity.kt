
package com.example.dormfix

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

class FeedActivity : AppCompatActivity() {

    private var all = listOf<Issue>()

    private var listener: ListenerRegistration? = null

    private val adapter = IssueAdapter { issue ->
        meToo(issue)
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_feed)

        findViewById<RecyclerView>(R.id.rvIssues).adapter = adapter

        findViewById<Button>(R.id.btnReport).setOnClickListener {

            startActivity(
                Intent(this, ReportIssueActivity::class.java)
            )
        }
    }

    override fun onStart() {

        super.onStart()

        listener = FirebaseFirestore.getInstance()
            .collection("issues")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {

                    Toast.makeText(
                        this,
                        error.message,
                        Toast.LENGTH_LONG
                    ).show()

                } else if (snapshot != null) {

                    all = snapshot.toObjects(Issue::class.java)

                    show()
                }
            }
    }

    override fun onStop() {

        listener?.remove()

        super.onStop()
    }

    private fun show() {

        adapter.submitList(all)
    }

    private fun meToo(issue: Issue) {

        Toast.makeText(
            this,
            "Me Too comes on Day 6",
            Toast.LENGTH_SHORT
        ).show()
    }
}
