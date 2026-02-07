package com.example.documentgenerator.view;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import com.example.documentgenerator.R;

public class SplashScreenActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_screen);
        openMainActivity();
    }

    protected void openMainActivity() {
        new Handler().postDelayed(() -> {
            startActivity(new Intent(this, GenerateFileActivity.class));
            finish();
        }, 2000); // 2-second delay
    }
}