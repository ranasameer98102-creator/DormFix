package com.example.dormfix

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

class FeedActivity : AppCompatActivity() {
    private var all = listOf<Issue>()
    private var listener: ListenerRegistration? = null
    private val adapter = IssueAdapter { issue -> meToo(issue) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_feed)
        findViewById<RecyclerView>(R.id.rvIssues).adapter = adapter
        findViewById<Button>(R.id.btnReport).setOnClickListener {
            startActivity(Intent(this, ReportIssueActivity::class.java))
        }
        setupFilters()
    }

    override fun onStart() {
        super.onStart()
        listener = FirebaseFirestore.getInstance().collection("issues")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Toast.makeText(this, error.message, Toast.LENGTH_LONG).show()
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

    private fun setupFilters() {
        fun fill(id: Int, options: List<String>) {
            val spinner = findViewById<Spinner>(id)
            spinner.adapter = ArrayAdapter(
                this,
                android.R.layout.simple_spinner_dropdown_item, options
            )
            spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, i: Long) =
                    show()

                override fun onNothingSelected(p: AdapterView<*>?) = Unit
            }
        }
        fill(
            R.id.spFilterBlock,
            listOf(getString(R.string.all_blocks)) + resources.getStringArray(R.array.blocks)
        )
        fill(
            R.id.spFilterCategory,
            listOf(getString(R.string.all_categories)) + resources.getStringArray(R.array.categories)
        )
        fill(
            R.id.spFilterStatus,
            listOf(getString(R.string.all_statuses)) + resources.getStringArray(R.array.statuses)
        )
        fill(
            R.id.spSort,
            listOf(getString(R.string.newest), getString(R.string.most_upvoted))
        )
    }

    private fun show() {
        val block = findViewById<Spinner>(R.id.spFilterBlock)
        val category = findViewById<Spinner>(R.id.spFilterCategory)
        val status = findViewById<Spinner>(R.id.spFilterStatus)

        fun matches(spinner: Spinner, value: String) =
            spinner.selectedItemPosition <= 0 || spinner.selectedItem == value

        var list = all.filter {
            matches(block, it.block) && matches(category, it.category) && matches(status, it.status)
        }
        if (findViewById<Spinner>(R.id.spSort).selectedItemPosition == 1) {
            list = list.sortedByDescending { it.upvoteCount }
        }
        adapter.submitList(list)
    }

    private fun meToo(issue: Issue) {
        IssueRepository.meToo(issue.id).addOnFailureListener(this) { e ->
            Toast.makeText(this, getString(R.string.failed, e.message), Toast.LENGTH_LONG).show()
        }
    }
}