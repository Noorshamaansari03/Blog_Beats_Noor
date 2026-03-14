package com.example.blogbeats;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.example.blogbeats.Model.BlogItemModel;
import com.example.blogbeats.adapter.BlogAdapter;
import com.example.blogbeats.databinding.ActivityMainBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private DatabaseReference databaseReference;
    private FirebaseAuth auth;
    private DatabaseReference userReference;
    private ArrayList<BlogItemModel> blogItems = new ArrayList<>();
    private BlogAdapter blogAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        binding.saveArticleButton.setOnClickListener(view -> {
            Intent intent = new Intent(this, SavedArticlesActivity.class);
            startActivity(intent);
        });


        //to go profile activity
        binding.profileImage.setOnClickListener(view -> {
            Intent intent = new Intent(this, ProfileActivity.class);
            startActivity(intent);
        });

        auth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance("https://blog-beats-e7812-default-rtdb.asia-southeast1.firebasedatabase.app")
                .getReference().child("blogs");

        String userId = auth.getCurrentUser () != null ? auth.getCurrentUser ().getUid() : null;

        if (userId != null) {
            loadUserProfileImage(userId);
        }

        // Set up the RecyclerView and Adapter
        blogAdapter = new BlogAdapter(blogItems);
        binding.blogRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.blogRecyclerView.setAdapter(blogAdapter);

        // Fetch data from Firebase Realtime Database
        fetchBlogData();

        // Set up the floating action button click listener
        binding.floatingAddArticleButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddArticleActivity.class);
            startActivityForResult(intent, 1); // Start for result to get new blog post
        });
    }

    private void fetchBlogData() {
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                blogItems.clear(); // Clear the existing list to avoid duplicates
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    BlogItemModel blogItem = postSnapshot.getValue(BlogItemModel.class);
                    if (blogItem != null) {
                        // Check if the item is already in the list to avoid duplicates
                        if (!containsBlogItem(blogItem)) {
                            blogItems.add(blogItem);
                        }
                    }
                }

                // Reverse the list to show the latest blogs at the top
                Collections.reverse(blogItems);

                // Notify the adapter that the data has changed
                blogAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(MainActivity.this, "Blog loading failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean containsBlogItem(BlogItemModel newItem) {
        if (newItem == null || newItem.getPostId() == null) {
            return false; // If the new item or its postId is null, we can't check for duplicates
        }
        for (BlogItemModel item : blogItems) {
            if (item.getPostId() != null && item.getPostId().equals(newItem.getPostId())) {
                return true; // Found a duplicate
            }
        }
        return false; // No duplicate found
    }


    private void loadUserProfileImage(String userId) {
        userReference = FirebaseDatabase.getInstance("https://blog-beats-e7812-default-rtdb.asia-southeast1.firebasedatabase.app")
                .getReference().child("users").child(userId);

        userReference.child("profileImage").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                String profileImageUrl = snapshot.getValue(String.class);
                if (profileImageUrl != null) {
                    Glide.with(MainActivity.this)
                            .load(profileImageUrl)
                            .into(binding.profileImage);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(MainActivity.this, "Error loading profile image", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK) {
            // Assuming the new blog post is passed back in the intent
            BlogItemModel newBlogItem = data.getParcelableExtra("newBlogItem");
            if (newBlogItem != null) {
                // Check for duplicates before adding
                if (!containsBlogItem(newBlogItem)) {
                    // Add the new blog item to the top of the list
                    blogItems.add(0, newBlogItem);
                    blogAdapter.notifyItemInserted(0);
                    binding.blogRecyclerView.scrollToPosition(0); // Scroll to the top
                }
            }
        }
    }
}