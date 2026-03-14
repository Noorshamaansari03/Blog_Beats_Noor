package com.example.blogbeats;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.blogbeats.databinding.ActivityProfileBinding;
import com.example.blogbeats.register.WelcomeActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ProfileActivity extends AppCompatActivity {

    private ActivityProfileBinding binding;
    private DatabaseReference databaseReference;
    private FirebaseAuth auth;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        binding.addNewBlogBtn.setOnClickListener(view -> {
            Intent intent = new Intent(this, AddArticleActivity.class);
            startActivity(intent);
        });


        //to logout
        binding.logoutBtn.setOnClickListener(view -> {
            auth.signOut();

            Intent intent = new Intent(this, WelcomeActivity.class);
            startActivity(intent);
            finish();
        });


        //go to your article activity
        binding.yourBlogBtn.setOnClickListener(view -> {
            Intent intent = new Intent(this, ArticleActivity.class);
            startActivity(intent);
        });



        // Initialize Firebase references
        databaseReference = FirebaseDatabase.getInstance("https://blog-beats-e7812-default-rtdb.asia-southeast1.firebasedatabase.app")
                .getReference().child("users");
        auth = FirebaseAuth.getInstance();

        // Retrieve the current user ID
        userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;

        // Load user profile data if user ID is valid
        if (userId != null) {
            loadUserProfileData(userId);
        }
    }

    private void loadUserProfileData(String userId) {
        DatabaseReference userReference = databaseReference.child(userId);

        // Load user profile image
        userReference.child("profileImage").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String profileImageUrl = snapshot.getValue(String.class);
                if (profileImageUrl != null) {
                    Glide.with(ProfileActivity.this)
                            .load(profileImageUrl)
                            .into(binding.userProfile);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ProfileActivity.this, "Failed to load user image", Toast.LENGTH_SHORT).show();
            }
        });

        // Load user name
        userReference.child("name").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String userName = snapshot.getValue(String.class);
                if (userName != null) {
                    binding.username.setText(userName);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ProfileActivity.this, "Failed to load user name", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
