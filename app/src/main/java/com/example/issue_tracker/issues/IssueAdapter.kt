package com.example.issue_tracker.issues
import com.example.issue_tracker.R
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class IssueAdapter(
    private val onClick: (IssueEntity) -> Unit,
    private val onLongClick: (IssueEntity) -> Unit
) : ListAdapter<IssueEntity, IssueAdapter.IssueViewHolder>(DiffCallback) {

    class IssueViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.tvTitle)
        val description: TextView = view.findViewById(R.id.tvDescription)
        val info: TextView = view.findViewById(R.id.tvInfo)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IssueViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_issue, parent, false)
        return IssueViewHolder(view)
    }

    override fun onBindViewHolder(holder: IssueViewHolder, position: Int) {
        val issue = getItem(position)

        holder.title.text = issue.title

        holder.description.text = issue.description
        holder.description.visibility =
            if (issue.description.isNullOrBlank()) View.GONE else View.VISIBLE

        val date = dateFormat.format(Date(issue.creationDate))
        holder.info.text = "${issue.priority} · ${issue.status} · $date"

        holder.itemView.alpha = if (issue.status == Status.CLOSED) 0.5f else 1f

        holder.itemView.setOnClickListener { onClick(issue) }
        holder.itemView.setOnLongClickListener {
            onLongClick(issue)
            true
        }
    }

    companion object {
        private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

        private val DiffCallback = object : DiffUtil.ItemCallback<IssueEntity>() {
            override fun areItemsTheSame(oldItem: IssueEntity, newItem: IssueEntity) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: IssueEntity, newItem: IssueEntity) =
                oldItem == newItem
        }
    }
}