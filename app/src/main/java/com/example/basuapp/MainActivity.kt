package com.example.basuapp

import android.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: NoteAdapter
    private val notes = mutableListOf<Note>()
    private val prefsName = "basu_notes_prefs"
    private val notesKey = "notes_json"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        loadNotes()

        val recyclerView = findViewById<RecyclerView>(R.id.notesRecyclerView)
        val addNoteButton = findViewById<Button>(R.id.addNoteButton)

        adapter = NoteAdapter(
            notes,
            onTitleChanged = { saveNotes() },
            onDelete = { position ->
                notes.removeAt(position)
                adapter.notifyItemRemoved(position)
                saveNotes()
            },
            onContentClick = { position ->
                showEditContentDialog(position)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        addNoteButton.setOnClickListener {
            notes.add(0, Note("", ""))
            adapter.notifyItemInserted(0)
            saveNotes()
        }
    }

    private fun showEditContentDialog(position: Int) {
        if (position < 0 || position >= notes.size) return

        val input = EditText(this)
        input.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
        input.minLines = 4
        input.setText(notes[position].content)
        input.setSelection(input.text.length)

        val padding = (16 * resources.displayMetrics.density).toInt()
        input.setPadding(padding, padding, padding, padding)

        AlertDialog.Builder(this)
            .setTitle("Edit Content")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                notes[position].content = input.text.toString()
                adapter.notifyItemChanged(position)
                saveNotes()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun saveNotes() {
        val jsonArray = JSONArray()
        for (note in notes) {
            val obj = JSONObject()
            obj.put("title", note.title)
            obj.put("content", note.content)
            jsonArray.put(obj)
        }
        getSharedPreferences(prefsName, MODE_PRIVATE)
            .edit()
            .putString(notesKey, jsonArray.toString())
            .apply()
    }

    private fun loadNotes() {
        val json = getSharedPreferences(prefsName, MODE_PRIVATE)
            .getString(notesKey, null) ?: return
        val jsonArray = JSONArray(json)
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            notes.add(Note(obj.optString("title", ""), obj.optString("content", "")))
        }
    }
}
