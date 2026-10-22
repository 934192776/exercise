package com.example.exercise;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class FirebaseActivity extends AppCompatActivity {

    EditText etSearch, etTitle, etAuthor, etYear, etGenre;
    Button btnAdd, btnSearch;
    RecyclerView recyclerView;
    FirebaseBookAdapter adapter;
    List<BookEntity> bookList = new ArrayList<>();
    List<BookEntity> filteredList = new ArrayList<>();
    DatabaseReference ref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_firebase);

        etSearch = findViewById(R.id.etSearch);
        etTitle = findViewById(R.id.etTitle);
        etAuthor = findViewById(R.id.etAuthor);
        etYear = findViewById(R.id.etYear);
        etGenre = findViewById(R.id.etGenre);
        btnAdd = findViewById(R.id.btnAdd);
        btnSearch = findViewById(R.id.btnSearch);
        recyclerView = findViewById(R.id.recyclerViewFirebase);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        ref = FirebaseDatabase.getInstance().getReference("Books");

        adapter = new FirebaseBookAdapter(filteredList, new FirebaseBookAdapter.OnItemClickListener() {
            @Override
            public void onUpdate(BookEntity book) {
                showUpdateDialog(book);
            }

            @Override
            public void onDelete(BookEntity book) {
                ref.child(book.getId()).removeValue();
                Toast.makeText(FirebaseActivity.this, "Deleted", Toast.LENGTH_SHORT).show();
            }
        });
        recyclerView.setAdapter(adapter);

        // 读取数据
        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                bookList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    BookEntity book = ds.getValue(BookEntity.class);
                    if (book != null) {
                        book.setId(ds.getKey());
                        bookList.add(book);
                    }
                }
                filteredList.clear();
                filteredList.addAll(bookList);
                adapter.notifyDataSetChanged();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        // 添加
        btnAdd.setOnClickListener(v -> {
            String t = etTitle.getText().toString();
            String a = etAuthor.getText().toString();
            String y = etYear.getText().toString();
            String g = etGenre.getText().toString();

            if(TextUtils.isEmpty(t)) { Toast.makeText(this, "Title required", Toast.LENGTH_SHORT).show(); return; }

            String id = ref.push().getKey();
            BookEntity book = new BookEntity(t, a, y, g);
            if(id != null){
                ref.child(id).setValue(book);
                Toast.makeText(this, "Added", Toast.LENGTH_SHORT).show();
                etTitle.setText(""); etAuthor.setText(""); etYear.setText(""); etGenre.setText("");
            }
        });

        // 搜索
        btnSearch.setOnClickListener(v -> {
            String keyword = etSearch.getText().toString().toLowerCase();
            filteredList.clear();
            for (BookEntity b : bookList) {
                if (b.getTitle().toLowerCase().contains(keyword) || b.getAuthor().toLowerCase().contains(keyword)) {
                    filteredList.add(b);
                }
            }
            adapter.notifyDataSetChanged();
        });
    }

    private void showUpdateDialog(BookEntity book) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Update Book");
        View view = getLayoutInflater().inflate(R.layout.dialog_update_book, null);
        EditText uTitle = view.findViewById(R.id.upTitle);
        EditText uAuthor = view.findViewById(R.id.upAuthor);

        uTitle.setText(book.getTitle());
        uAuthor.setText(book.getAuthor());
        builder.setView(view);

        builder.setPositiveButton("Update", (dialog, which) -> {
            book.setTitle(uTitle.getText().toString());
            book.setAuthor(uAuthor.getText().toString());
            ref.child(book.getId()).setValue(book);
            Toast.makeText(this, "Updated", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}