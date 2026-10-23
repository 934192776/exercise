package com.example.exercise;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 确保这里的布局名字是你主页的布局（通常叫 activity_main）
        setContentView(R.layout.activity_main);

        // 找到两个按钮卡片
        CardView btnExerciseA = findViewById(R.id.btnExerciseA);
        CardView btnExerciseB = findViewById(R.id.btnExerciseB);

        // 点击橙色卡片去 Exercise A (Firebase 数据库)
        btnExerciseA.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, FirebaseActivity.class);
            startActivity(intent);
        });

        // 点击蓝色卡片去 Exercise B (API 网络请求)
        btnExerciseB.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ApiActivity.class);
            startActivity(intent);
        });
    }
}