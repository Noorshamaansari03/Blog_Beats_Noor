package com.example.blogbeats.register;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.blogbeats.MainActivity;
import com.example.blogbeats.R;
import com.example.blogbeats.SignInAndRegistrationActivity;
import com.example.blogbeats.databinding.ActivityWelcomeBinding;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class WelcomeActivity extends AppCompatActivity {

    private ActivityWelcomeBinding binding;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize view binding
        binding = ActivityWelcomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize FirebaseAuth
        auth = FirebaseAuth.getInstance();

        // Check if the user is already signed in
        checkUserStatus();

        // Set click listener for login button
        binding.loginButton.setOnClickListener(view -> {
            // Navigate to SignInAndRegistrationActivity for login
            Intent intent = new Intent(WelcomeActivity.this, SignInAndRegistrationActivity.class);
            intent.putExtra("action", "login");
            startActivity(intent);
            finish();
        });

        // Set click listener for register button
        binding.registerButton.setOnClickListener(view -> {
            // Navigate to SignInAndRegistrationActivity for registration
            Intent intent = new Intent(WelcomeActivity.this, SignInAndRegistrationActivity.class);
            intent.putExtra("action", "register");
            startActivity(intent);
            finish();
        });
    }

    private void checkUserStatus() {
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser != null && currentUser.isEmailVerified()) {
            // User is signed in and email is verified, navigate to MainActivity
            Intent intent = new Intent(WelcomeActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish(); // Close WelcomeActivity
        }
        // If no user is signed in or email is not verified, stay on WelcomeActivity
    }
}
