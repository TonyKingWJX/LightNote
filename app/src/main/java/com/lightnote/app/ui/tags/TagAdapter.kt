package com.lightnote.app.ui.tags

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.lightnote.app.R
import com.lightnote.app.data.local.entity.Tag

class TagAdapter(
    private val onDeleteClick: (Tag) -> Unit
) : ListAdapter<Tag, TagAdapter.TagViewHolder>(TagDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TagViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tag, parent, false)
        return TagViewHolder(view)
    }

    override fun onBindViewHolder(holder: TagViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TagViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val colorDot: View = itemView.findViewById(R.id.tagColorDot)
        private val tvName: TextView = itemView.findViewById(R.id.tvTagName)
        private val tvCount: TextView = itemView.findViewById(R.id.tvTagNoteCount)
        private val btnDelete: ImageView = itemView.findViewById(R.id.btnDeleteTag)

        fun bind(tag: Tag) {
            tvName.text = tag.name

            // Color dot
            val colorHex = Tag.getColor(tag.colorIndex)
            colorDot.background?.setTint(Color.parseColor(colorHex))

            // Note count
            tvCount.text = if (tag.noteCount > 0) "${tag.noteCount} 篇" else ""

            btnDelete.setOnClickListener { onDeleteClick(tag) }
        }
    }

    class TagDiffCallback : DiffUtil.ItemCallback<Tag>() {
        override fun areItemsTheSame(oldItem: Tag, newItem: Tag) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Tag, newItem: Tag) = oldItem == newItem
    }
}
