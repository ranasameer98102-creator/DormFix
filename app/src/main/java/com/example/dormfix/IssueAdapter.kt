
package com.example.dormfix

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth

class IssueAdapter(
    private val onMeToo: (Issue) -> Unit
) : ListAdapter<Issue, IssueAdapter.Holder>(Diff) {

    class Holder(view: View) : RecyclerView.ViewHolder(view)

    object Diff : DiffUtil.ItemCallback<Issue>() {

        override fun areItemsTheSame(
            oldItem: Issue,
            newItem: Issue
        ) = oldItem.id == newItem.id

        override fun areContentsTheSame(
            oldItem: Issue,
            newItem: Issue
        ) = oldItem == newItem
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ) = Holder(
        LayoutInflater.from(parent.context)
            .inflate(R.layout.item_issue, parent, false)
    )

    override fun onBindViewHolder(
        holder: Holder,
        position: Int
    ) {

        val issue = getItem(position)
        val v = holder.itemView

        v.findViewById<TextView>(R.id.tvTitle).text =
            issue.title

        v.findViewById<TextView>(R.id.tvDescription).text =
            issue.description

        v.findViewById<TextView>(R.id.tvInfo).text =
            v.context.getString(
                R.string.issue_info,
                issue.block,
                issue.category,
                issue.status
            )

        val image: Any = issue.photo?.toBytes() ?: issue.imageUrl

        Glide.with(v)
            .load(image)
            .centerCrop()
            .into(v.findViewById(R.id.ivItem))

        val button = v.findViewById<Button>(R.id.btnMeToo)

        button.text = v.context.getString(
            R.string.me_too,
            issue.upvoteCount
        )

        button.isEnabled =
            FirebaseAuth.getInstance().currentUser?.uid !in issue.upvotedBy

        button.setOnClickListener {
            onMeToo(issue)
        }
    }
}
