package com.example.braindump;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class editNoteActivity extends AppCompatActivity {

    private EditText editNoteTitle, editNoteContent;
    private String noteId;
    private FirebaseFirestore firebaseFirestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_note);

        editNoteTitle = findViewById(R.id.editNoteTitle);
        editNoteContent = findViewById(R.id.editNoteContent);
        FloatingActionButton saveBtn = findViewById(R.id.saveEditNote);

        firebaseFirestore = FirebaseFirestore.getInstance();

        Intent intent = getIntent();

        if (intent == null || intent.getExtras() == null) {
            Toast.makeText(this, "No data found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        noteId = intent.getStringExtra(NotesActivity.EXTRA_NOTE_ID);
        String title = intent.getStringExtra(NotesActivity.EXTRA_TITLE);
        String content = intent.getStringExtra(NotesActivity.EXTRA_CONTENT);

        editNoteTitle.setText(title == null ? "" : title);
        editNoteContent.setText(content == null ? "" : content);

        Toolbar toolbar = findViewById(R.id.toolbarOfEditNote);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        saveBtn.setOnClickListener(v -> {

            String newTitle = editNoteTitle.getText().toString().trim();
            String newContent = editNoteContent.getText().toString().trim();

            if (newTitle.isEmpty() || newContent.isEmpty()) {
                Toast.makeText(this,
                        "Fields cannot be empty",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            DocumentReference docRef = firebaseFirestore.collection("notes")
                    .document(FirebaseAuth.getInstance().getUid())
                    .collection("myNotes")
                    .document(noteId);

            Map<String, Object> note = new HashMap<>();
            note.put("title", newTitle);
            note.put("content", newContent);

            docRef.set(note)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this,
                                "Note Updated",Toast.LENGTH_SHORT).show();finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    "Update Failed",
                                    Toast.LENGTH_SHORT).show());
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
        }
        return super.onOptionsItemSelected(item);
    }
}