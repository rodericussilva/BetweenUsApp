package com.example.betweenus;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class MuralAdapter extends RecyclerView.Adapter<MuralAdapter.ViewHolder> {

    private Context context;
    private List<PostModel> list;
    private FirebaseFirestore db;
    private String coupleId;

    public MuralAdapter(
            Context context,
            List<PostModel> list,
            String coupleId
    ) {
        this.context = context;
        this.list = list;
        this.coupleId = coupleId;
        this.db = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view = LayoutInflater.from(context)
                .inflate(
                        R.layout.item_post,
                        parent,
                        false
                );

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ) {

        PostModel post = list.get(position);

        holder.txtAuthor.setText(post.getAuthorName());

        String texto = post.getText();

        if (post.isEdited()) {
            texto += "\n(editado)";
        }

        holder.txtPost.setText(texto);

        holder.btnDelete.setOnClickListener(v ->

                db.collection("couples")
                        .document(coupleId)
                        .collection("mural")
                        .document(post.getId())
                        .delete()

        );

        holder.btnEdit.setOnClickListener(v -> {

            EditText edt = new EditText(context);

            edt.setText(post.getText());

            new AlertDialog.Builder(context)
                    .setTitle("Editar publicação")
                    .setView(edt)

                    .setPositiveButton(
                            "Salvar",
                            (dialog, which) ->

                                    db.collection("couples")
                                            .document(coupleId)
                                            .collection("mural")
                                            .document(post.getId())
                                            .update(
                                                    "text",
                                                    edt.getText().toString().trim(),
                                                    "edited",
                                                    true
                                            )
                    )

                    .setNegativeButton(
                            "Cancelar",
                            null
                    )

                    .show();

        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtAuthor;
        TextView txtPost;

        ImageView btnEdit;
        ImageView btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            txtAuthor = itemView.findViewById(R.id.txtAuthor);
            txtPost = itemView.findViewById(R.id.txtPost);

            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}