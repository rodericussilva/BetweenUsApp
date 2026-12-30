package com.example.betweenus;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class MuralActivity extends AppCompatActivity {

    private EditText edtMural;
    private ImageView btnSave;
    private RecyclerView recyclerPosts;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private String coupleId;

    private ArrayList<PostModel> list;
    private MuralAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_mural);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        edtMural = findViewById(R.id.edtMural);
        btnSave = findViewById(R.id.btnSave);
        recyclerPosts = findViewById(R.id.recyclerPosts);

        list = new ArrayList<>();

        recyclerPosts.setLayoutManager(
                new LinearLayoutManager(this)
        );

        loadCouple();
    }

    private void loadCouple() {

        String uid = auth.getCurrentUser().getUid();

        db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(doc -> {

                    coupleId = doc.getString("coupleId");

                    adapter = new MuralAdapter(
                            this,
                            list,
                            coupleId
                    );

                    recyclerPosts.setAdapter(adapter);

                    loadPosts();

                    btnSave.setOnClickListener(v -> savePost());
                });
    }

    private void savePost() {

        String text = edtMural.getText().toString().trim();

        if(text.isEmpty()){
            return;
        }

        Map<String,Object> map = new HashMap<>();

        map.put("text", text);
        map.put("authorName", auth.getCurrentUser().getDisplayName());
        map.put("edited", false);
        map.put("timestamp", FieldValue.serverTimestamp());

        db.collection("couples")
                .document(coupleId)
                .collection("mural")
                .add(map)
                .addOnSuccessListener(doc -> {

                    edtMural.setText("");

                    Toast.makeText(
                            this,
                            "Publicado ❤️",
                            Toast.LENGTH_SHORT
                    ).show();
                });
    }

    private void loadPosts() {

        db.collection("couples")
                .document(coupleId)
                .collection("mural")
                .addSnapshotListener((value,error)->{

                    if(value == null) return;

                    list.clear();

                    for(DocumentSnapshot doc : value.getDocuments()){

                        PostModel post =
                                doc.toObject(PostModel.class);

                        if(post != null){

                            post.setId(doc.getId());

                            list.add(post);
                        }
                    }

                    adapter.notifyDataSetChanged();
                });
    }
}