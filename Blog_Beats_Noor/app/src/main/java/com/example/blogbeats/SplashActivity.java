package com.example.blogbeats;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.example.blogbeats.register.WelcomeActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SplashActivity extends AppCompatActivity {
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Initialize FirebaseAuth
        auth = FirebaseAuth.getInstance();

        // Delay for a few seconds (e.g., 2 seconds)
        new Handler().postDelayed(() -> checkUserStatus(), 2000); // Adjust the delay time as needed
    }

    private void checkUserStatus() {
        FirebaseUser currentUser = auth.getCurrentUser();
        Intent intent;
        if (currentUser != null) {
            if (currentUser.isEmailVerified()) {
                // User is signed in and email is verified
                intent = new Intent(SplashActivity.this, MainActivity.class);
                Log.d("SplashActivity", "User is signed in and email is verified.");
            } else {
                // User is signed in but email is not verified
                intent = new Intent(SplashActivity.this, WelcomeActivity.class);
                Log.d("SplashActivity", "User is signed in but email is not verified.");
            }
        } else {
            // User is not signed in
            intent = new Intent(SplashActivity.this, WelcomeActivity.class);
            Log.d("SplashActivity", "User is not signed in.");
        }
        startActivity(intent);
        finish(); // Close SplashActivity
    }

}
