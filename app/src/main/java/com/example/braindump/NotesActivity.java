package com.example.braindump;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.firebase.ui.firestore.FirestoreRecyclerAdapter;
import com.firebase.ui.firestore.FirestoreRecyclerOptions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class NotesActivity extends AppCompatActivity {

    public static final String EXTRA_TITLE = "extra_title";
    public static final String EXTRA_CONTENT = "extra_content";
    public static final String EXTRA_NOTE_ID = "extra_note_id";

    private FirebaseUser firebaseUser;
    private FirebaseFirestore firebaseFirestore;
    private FirestoreRecyclerAdapter<FireBasemodel, NoteViewHolder> noteAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes);

        FloatingActionButton fab = findViewById(R.id.createNoteFeb);
        RecyclerView recyclerView = findViewById(R.id.recycler);

        firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        firebaseFirestore = FirebaseFirestore.getInstance();

        if (firebaseUser == null) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        recyclerView.setLayoutManager(
                new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        );
        recyclerView.setItemAnimator(null);

        Query query = firebaseFirestore.collection("notes")
                .document(firebaseUser.getUid())
                .collection("myNotes")
                .orderBy("title", Query.Direction.ASCENDING);

        FirestoreRecyclerOptions<FireBasemodel> options =
                new FirestoreRecyclerOptions.Builder<FireBasemodel>()
                        .setQuery(query, FireBasemodel.class)
                        .setLifecycleOwner(this)
                        .build();

        noteAdapter = new FirestoreRecyclerAdapter<FireBasemodel, NoteViewHolder>(options) {

            @Override
            protected void onBindViewHolder(@NonNull NoteViewHolder holder,
                                            int position,
                                            @NonNull FireBasemodel model) {

                DocumentSnapshot snapshot = getSnapshots().getSnapshot(position);
                DocumentReference docRef = snapshot.getReference();
                String docId = snapshot.getId();

                holder.notetitle.setText(model.getTitle());
                holder.noteContent.setText(model.getContent());

                holder.note.setBackgroundColor(
                        getResources().getColor(getRandomColor(), null)
                );

                holder.itemView.setOnClickListener(v -> {
                    Intent intent = new Intent(v.getContext(), editNoteActivity.class);
                    intent.putExtra(EXTRA_TITLE, model.getTitle());
                    intent.putExtra(EXTRA_CONTENT, model.getContent());
                    intent.putExtra(EXTRA_NOTE_ID, docId);
                    v.getContext().startActivity(intent);
                });

                holder.menuButton.setOnClickListener(v -> {
                    PopupMenu popupMenu = new PopupMenu(v.getContext(), v);
                    popupMenu.setGravity(Gravity.END);

                    popupMenu.getMenu().add("Delete")
                            .setOnMenuItemClickListener(item -> {
                                docRef.delete();
                                Toast.makeText(NotesActivity.this,
                                        "Note Deleted",
                                        Toast.LENGTH_SHORT).show();
                                return true;
                            });

                    popupMenu.show();
                });
            }

            @NonNull
            @Override
            public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent,
                                                     int viewType) {
                View view = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.notes_layout, parent, false);
                return new NoteViewHolder(view);
            }
        };

        recyclerView.setAdapter(noteAdapter);

        fab.setOnClickListener(v ->
                startActivity(new Intent(this, Createnote.class)));
    }

    public static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView notetitle, noteContent;
        LinearLayout note;
        ImageView menuButton;

        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            notetitle = itemView.findViewById(R.id.noteTitle);
            noteContent = itemView.findViewById(R.id.noteContent);
            note = itemView.findViewById(R.id.note);
            menuButton = itemView.findViewById(R.id.menuPopButton);
        }
    }

    private int getRandomColor() {
        List<Integer> colors = new ArrayList<>();
        colors.add(R.color.gray);
        colors.add(R.color.pink);
        colors.add(R.color.lightGreen);
        colors.add(R.color.skyBlue);
        colors.add(R.color.color1);
        colors.add(R.color.color2);
        colors.add(R.color.color3);
        colors.add(R.color.color4);
        colors.add(R.color.color5);

        return colors.get(new Random().nextInt(colors.size()));
    }
}