package com.lightnote.app.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.lightnote.app.R
import com.lightnote.app.data.local.entity.Note
import com.lightnote.app.utils.NoteColorHelper
import com.lightnote.app.utils.getCardColorRes
import com.lightnote.app.utils.toRelativeTime
import android.widget.FrameLayout

class NoteAdapter(
    private val onItemClick: (Note) -> Unit,
    private val onItemLongClick: (Note) -> Unit,
    private val onFavoriteClick: (Note) -> Unit
) : ListAdapter<Note, NoteAdapter.NoteViewHolder>(NoteDiffCallback()) {

    private var lastAnimatedPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_note_card, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        holder.bind(getItem(position))

        // Entrance animation
        if (position > lastAnimatedPosition) {
            holder.itemView.alpha = 0f
            holder.itemView.translationY = 60f
            holder.itemView.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(350)
                .setStartDelay((position * 50).toLong().coerceAtMost(300))
                .setInterpolator(android.view.animation.DecelerateInterpolator())
                .start()
            lastAnimatedPosition = position
        }
    }

    override fun submitList(list: List<Note>?) {
        lastAnimatedPosition = -1
        super.submitList(list)
    }

    inner class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val tvTitle: TextView = itemView.findViewById(R.id.tvNoteTitle)
        private val tvContent: TextView = itemView.findViewById(R.id.tvNoteContent)
        private val tvDate: TextView = itemView.findViewById(R.id.tvNoteDate)
        private val tvWordCount: TextView = itemView.findViewById(R.id.tvWordCount)
        private val ivFavorite: ImageView = itemView.findViewById(R.id.ivFavorite)
        private val ivLock: ImageView = itemView.findViewById(R.id.ivLock)
        private val ivPin: ImageView = itemView.findViewById(R.id.ivPin)
        private val ivImage: ImageView = itemView.findViewById(R.id.ivNoteImage)

        fun bind(note: Note) {
            tvTitle.text = note.displayTitle
            tvContent.text = note.previewText
            tvDate.text = note.updatedAt.toRelativeTime()

            // Word count
            if (note.wordCount > 0) {
                tvWordCount.text = "${note.wordCount} 字"
                tvWordCount.visibility = View.VISIBLE
            } else {
                tvWordCount.visibility = View.GONE
            }

            // Favorite icon
            ivFavorite.apply {
                visibility = View.VISIBLE
                setImageResource(
                    if (note.isFavorite) R.drawable.ic_favorite
                    else R.drawable.ic_favorite_outline
                )
                setOnClickListener { onFavoriteClick(note) }
            }

            // Lock icon
            ivLock.visibility = if (note.isLocked) View.VISIBLE else View.GONE

            // Pin icon
            ivPin.visibility = if (note.isPinned) View.VISIBLE else View.GONE

            // Card color
            val colorRes = note.getCardColorRes()
            if (colorRes != android.R.color.transparent) {
                itemView.setBackgroundColor(
                    itemView.context.getColor(colorRes)
                )
            } else {
                itemView.setBackgroundColor(
                    itemView.context.getColor(R.color.note_card_default)
                )
            }

            // Content visibility for locked notes
            if (note.isLocked) {
                tvContent.text = "🔒 内容已锁定"
                tvContent.setTextColor(itemView.context.getColor(R.color.tag_red))
            } else {
                tvContent.setTextColor(
                    itemView.context.getColor(R.color.on_surface_variant)
                )
            }

            // Image preview
            if (note.imagePaths.isNotBlank()) {
                ivImage.visibility = View.VISIBLE
                // In a real app, you'd load the image with Glide/Coil
            } else {
                ivImage.visibility = View.GONE
            }

            // Click listeners
            itemView.setOnClickListener { onItemClick(note) }
            itemView.setOnLongClickListener {
                onItemLongClick(note)
                true
            }
        }
    }

    class NoteDiffCallback : DiffUtil.ItemCallback<Note>() {
        override fun areItemsTheSame(oldItem: Note, newItem: Note): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Note, newItem: Note): Boolean {
            return oldItem == newItem
        }
    }
}
