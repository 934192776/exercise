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
    private EditText etTitle, etAuthor, etPrice, etSearch;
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
        etSearch = findViewById(R.id.etSearch);

        btnAdd = findViewById(R.id.btnAdd);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        btnSearch = findViewById(R.id.btnSearch);

        rvBooks = findViewById(R.id.rvBooks);
        bookList = new ArrayList<>();
        bookAdapter = new BookAdapter(bookList, book -> {
            // 点击列表条目，自动填充内容到输入框
            selectedBookId = book.getId();
            etTitle.setText(book.getTitle());
            etAuthor.setText(book.getAuthor());
            etPrice.setText(String.valueOf(book.getPrice()));
        });
        rvBooks.setAdapter(bookAdapter);
        rvBooks.setLayoutManager(new LinearLayoutManager(this));

        // Firebase数据库引用，数据存在books节点下
        dbRef = FirebaseDatabase.getInstance().getReference("books");
        listenAllBooks();

        // 添加书籍
        btnAdd.setOnClickListener(v -> addBook());
        // 修改书籍
        btnUpdate.setOnClickListener(v -> updateBook());
        // 删除书籍
        btnDelete.setOnClickListener(v -> deleteBook());
        // 搜索书籍
        btnSearch.setOnClickListener(v -> searchBook(etSearch.getText().toString().trim()));
    }

    // 添加
    private void addBook(){
        String title = etTitle.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        if(title.isEmpty() || author.isEmpty() || priceStr.isEmpty()){
            Toast.makeText(FirebaseActivity.this, "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }
        double price = Double.parseDouble(priceStr);
        String id = dbRef.push().getKey();
        Book book = new Book(id, title, author, price);
        dbRef.child(id).setValue(book)
                .addOnSuccessListener(unused -> {
                    clearInput();
                    Toast.makeText(FirebaseActivity.this,"Add Success",Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(FirebaseActivity.this,"Add Failed: "+e.getMessage(),Toast.LENGTH_SHORT).show());
    }

    // 更新
    private void updateBook(){
        if(selectedBookId == null) return;
        String title = etTitle.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        if(title.isEmpty() || author.isEmpty() || priceStr.isEmpty()) return;
        double price = Double.parseDouble(priceStr);
        Book updatedBook = new Book(selectedBookId, title, author, price);
        dbRef.child(selectedBookId).setValue(updatedBook)
                .addOnSuccessListener(unused -> {
                    clearInput();
                    selectedBookId = null;
                    Toast.makeText(FirebaseActivity.this,"Update Success",Toast.LENGTH_SHORT).show();
                });
    }

    // 删除
    private void deleteBook(){
        if(selectedBookId == null) return;
        dbRef.child(selectedBookId).removeValue()
                .addOnSuccessListener(unused -> {
                    clearInput();
                    selectedBookId = null;
                    Toast.makeText(FirebaseActivity.this,"Delete Success",Toast.LENGTH_SHORT).show();
                });
    }

    // 实时监听全部书籍，自动刷新列表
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

    // 根据书名搜索
    private void searchBook(String keyword){
        dbRef.orderByChild("title")
                .startAt(keyword)
                .endAt(keyword + "\uf8ff")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<Book> resultList = new ArrayList<>();
                        for(DataSnapshot child : snapshot.getChildren()){
                            Book b = child.getValue(Book.class);
                            if(b != null) resultList.add(b);
                        }
                        bookAdapter.updateList(resultList);
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    // 清空输入框
    private void clearInput(){
        etTitle.setText("");
        etAuthor.setText("");
        etPrice.setText("");
    }
}
