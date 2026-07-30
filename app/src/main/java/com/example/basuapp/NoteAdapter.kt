package com.example.basuapp

import android.graphics.Color
import android.graphics.Paint
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class NoteAdapter(
    private val notes: MutableList<Note>,
    private val onTitleChanged: () -> Unit,
    private val onDelete: (Int) -> Unit,
    private val onContentClick: (Int) -> Unit
) : RecyclerView.Adapter<NoteAdapter.NoteViewHolder>() {

    class NoteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val titleEditText: EditText = view.findViewById(R.id.titleEditText)
        val contentText: TextView = view.findViewById(R.id.contentText)
        val deleteButton: TextView = view.findViewById(R.id.deleteButton)
        var watcher: TextWatcher? = null
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = notes[position]

        holder.watcher?.let { holder.titleEditText.removeTextChangedListener(it) }
        holder.titleEditText.setText(note.title)

        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val pos = holder.adapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    notes[pos].title = s.toString()
                    onTitleChanged()
                }
            }
        }
        holder.titleEditText.addTextChangedListener(watcher)
        holder.watcher = watcher

        if (note.content.isBlank()) {
            holder.contentText.text = "Tap to add content..."
            holder.contentText.setTextColor(Color.GRAY)
            holder.contentText.paintFlags = holder.contentText.paintFlags and Paint.UNDERLINE_TEXT_FLAG.inv()
        } else {
            holder.contentText.text = note.content
            holder.contentText.setTextColor(Color.parseColor("#1a73e8"))
            holder.contentText.paintFlags = holder.contentText.paintFlags or Paint.UNDERLINE_TEXT_FLAG
        }

        holder.contentText.setOnClickListener {
            onContentClick(holder.adapterPosition)
        }

        holder.deleteButton.setOnClickListener {
            onDelete(holder.adapterPosition)
        }
    }

    override fun getItemCount(): Int = notes.size
}
