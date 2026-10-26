package com.example.exercise;

import android.os.Bundle;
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
    private EditText etTitle, etAuthor, etPrice, etGenre, etSearch;
    private Button btnAdd, btnUpdate, btnDelete, btnSearch;
    private RecyclerView rvBooks;

    private List<Book> bookList;
    private BookAdapter bookAdapter;
    private String selectedBookId = null;

    private DatabaseReference dbRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_firebase);

        // 绑定所有控件
        etTitle = findViewById(R.id.etTitle);
        etAuthor = findViewById(R.id.etAuthor);
        etPrice = findViewById(R.id.etPrice);
        etGenre = findViewById(R.id.etGenre);
        etSearch = findViewById(R.id.etSearch);

        btnAdd = findViewById(R.id.btnAdd);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        btnSearch = findViewById(R.id.btnSearch);

        rvBooks = findViewById(R.id.rvBooks);
        bookList = new ArrayList<>();

        bookAdapter = new BookAdapter(bookList, book -> {
            selectedBookId = book.getId();
            etTitle.setText(book.getTitle());
            etAuthor.setText(book.getAuthor());
            etPrice.setText(String.valueOf(book.getPrice()));
            etGenre.setText(book.getGenre());
        });
        rvBooks.setAdapter(bookAdapter);
        rvBooks.setLayoutManager(new LinearLayoutManager(this));

        dbRef = FirebaseDatabase.getInstance().getReference("books");
        listenAllBooks();

        btnAdd.setOnClickListener(v -> addBook());
        btnUpdate.setOnClickListener(v -> updateBook());
        btnDelete.setOnClickListener(v -> deleteBook());
        btnSearch.setOnClickListener(v -> searchBook(etSearch.getText().toString().trim()));
    }

    private void addBook(){
        String title = etTitle.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String genre = etGenre.getText().toString().trim();

        if(title.isEmpty() || author.isEmpty() || priceStr.isEmpty() || genre.isEmpty()){
            Toast.makeText(FirebaseActivity.this, "Fill all 4 fields", Toast.LENGTH_SHORT).show();
            return;
        }
        double price = Double.parseDouble(priceStr);
        String id = dbRef.push().getKey();
        Book book = new Book(id, title, author, price, genre);
        dbRef.child(id).setValue(book)
                .addOnSuccessListener(unused -> {
                    clearInput();
                    Toast.makeText(FirebaseActivity.this,"Add Success",Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(FirebaseActivity.this,"Add Failed: "+e.getMessage(),Toast.LENGTH_SHORT).show());
    }

    private void updateBook(){
        if(selectedBookId == null) return;
        String title = etTitle.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String genre = etGenre.getText().toString().trim(); //

        if(title.isEmpty() || author.isEmpty() || priceStr.isEmpty() || genre.isEmpty()) return;
        double price = Double.parseDouble(priceStr);
        Book updatedBook = new Book(selectedBookId, title, author, price, genre);
        dbRef.child(selectedBookId).setValue(updatedBook)
                .addOnSuccessListener(unused -> {
                    clearInput();
                    selectedBookId = null;
                    Toast.makeText(FirebaseActivity.this,"Update Success",Toast.LENGTH_SHORT).show();
                });
    }

    private void deleteBook(){
        if(selectedBookId == null) return;
        dbRef.child(selectedBookId).removeValue()
                .addOnSuccessListener(unused -> {
                    clearInput();
                    selectedBookId = null;
                    Toast.makeText(FirebaseActivity.this,"Delete Success",Toast.LENGTH_SHORT).show();
                });
    }

    private void listenAllBooks(){
        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Book> tempList = new ArrayList<>();
                for(DataSnapshot child : snapshot.getChildren()){
                    Book book = child.getValue(Book.class);
                    if(book != null){
                        tempList.add(book);
                    }
                }
                bookAdapter.updateList(tempList);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }


    // 根据书名搜索 (优化版：本地模糊搜索，不区分大小写)
    private void searchBook(String keyword){
        // 如果搜索框是空的，重新加载所有数据
        if (keyword.isEmpty()) {
            listenAllBooks();
            return;
        }

        dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Book> resultList = new ArrayList<>();
                for(DataSnapshot child : snapshot.getChildren()){
                    Book b = child.getValue(Book.class);
                    // 本地模糊搜索，不区分大小写
                    if(b != null && b.getTitle().toLowerCase().contains(keyword.toLowerCase())){
                        resultList.add(b);
                    }
                }
                bookAdapter.updateList(resultList);
                if(resultList.isEmpty()){
                    Toast.makeText(FirebaseActivity.this, "No books found", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }


    private void clearInput(){
        etTitle.setText("");
        etAuthor.setText("");
        etPrice.setText("");
        etGenre.setText("");
    }
}