package com.example.blogbeats;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.blogbeats.Model.BlogItemModel;
import com.example.blogbeats.Model.UserData;
import com.example.blogbeats.databinding.ActivityAddArticleBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddArticleActivity extends AppCompatActivity {

    private ActivityAddArticleBinding binding;
    private FirebaseDatabase database;
    private FirebaseAuth auth;
    private DatabaseReference blogsReference;
    private DatabaseReference userReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityAddArticleBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize Firebase instances with URL
        database = FirebaseDatabase.getInstance("https://blog-beats-e7812-default-rtdb.asia-southeast1.firebasedatabase.app");
        auth = FirebaseAuth.getInstance();

        // Reference paths for "blogs" and "users" with the URL
        blogsReference = database.getReference("blogs");
        userReference = database.getReference("users");

        binding.bakbtn.setOnClickListener(view -> {
            finish();
        });

        binding.addBlogBtn.setOnClickListener(view -> {
            String title = binding.blogTitle.getText().toString().trim();
            String description = binding.blogDescription.getText().toString().trim();

            if (title.isEmpty() || description.isEmpty()) {
                Toast.makeText(this, "Please fill all the fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // Get current user
            FirebaseUser user = auth.getCurrentUser();

            if (user != null) {
                String userId = user.getUid();

                // Fetch user name and user profile from database
                userReference.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        UserData userData = snapshot.getValue(UserData.class);

                        if (userData != null) {
                            String userNameFromDB = userData.getName();
                            String userImageUrlFromDB = userData.getProfileImage();

                            String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

                            // Create a BlogItemModel
                            BlogItemModel blogItem = new BlogItemModel(
                                    title,
                                    userNameFromDB,
                                    currentDate,
                                    description,
                                    0,
                                    userImageUrlFromDB,
                                    userId
                            );

                            // Generate a unique key for the blog post
                            String key = blogsReference.push().getKey();
                            if (key != null) {
                                blogItem.setPostId(key);
                                // Save the blog item to the database
                                blogsReference.child(key).setValue(blogItem).addOnCompleteListener(task -> {
                                    if (task.isSuccessful()) {
                                        Toast.makeText(AddArticleActivity.this, "Blog added successfully", Toast.LENGTH_SHORT).show();

                                        //clear the input fields
                                        binding.blogTitle.setText("");
                                        binding.blogDescription.setText("");
                                    } else {
                                        Toast.makeText(AddArticleActivity.this, "Failed to add blog", Toast.LENGTH_SHORT).show();
                                    }
                                });
                            }
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        Toast.makeText(AddArticleActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
