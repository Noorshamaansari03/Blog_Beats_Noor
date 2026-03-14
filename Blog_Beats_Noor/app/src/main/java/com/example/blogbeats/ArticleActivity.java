package com.example.blogbeats;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.blogbeats.Model.BlogItemModel;
import com.example.blogbeats.adapter.ArticleAdapter;
import com.example.blogbeats.databinding.ActivityArticleBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class ArticleActivity extends AppCompatActivity implements ArticleAdapter.OnItemClickListener {

    private ActivityArticleBinding binding;
    private DatabaseReference databaseReference;
    private FirebaseAuth auth;
    private ArticleAdapter blogAdapter;
    private String currentUserId;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityArticleBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.bkkBtn.setOnClickListener(view -> finish());

        auth = FirebaseAuth.getInstance();
        currentUserId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;

        binding.ArticleRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize the adapter with this activity as the listener
        blogAdapter = new ArticleAdapter(this, new ArrayList<>(), this);
        binding.ArticleRecyclerView.setAdapter(blogAdapter);

        // Reference to Firebase database
        databaseReference = FirebaseDatabase.getInstance("https://blog-beats-e7812-default-rtdb.asia-southeast1.firebasedatabase.app")
                .getReference().child("blogs");

        loadSavedBlogs();
    }

    // Load blogs data from Firebase
    private void loadSavedBlogs() {
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                ArrayList<BlogItemModel> blogSavedList = new ArrayList<>();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    BlogItemModel blogSaved = postSnapshot.getValue(BlogItemModel.class);
                    if (blogSaved != null && currentUserId != null && currentUserId.equals(blogSaved.getUserId())) {
                        blogSavedList.add(blogSaved);
                    }
                }
                blogAdapter.setData(blogSavedList);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(ArticleActivity.this, "Error loading Saved blogs", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Handle edit button click
    @Override
    public void onEditClick(BlogItemModel blogItem) {
        // Navigate to edit screen or show a dialog
        Intent intent = new Intent(ArticleActivity.this, EditBlogActivity.class);
        intent.putExtra("blogItem", blogItem);
        startActivity(intent);
    }

    // Handle read more button click
    @Override
    public void onReadMore(BlogItemModel blogItem) {
        // Open a detailed view for the blog post
        Intent intent = new Intent(ArticleActivity.this, ReadMoreActivity.class);
        intent.putExtra("blogItem", blogItem);
        startActivity(intent);
    }

    // Handle delete button click
    @Override
    public void onDeleteClick(BlogItemModel blogItem) {
        deleteBlogPost(blogItem);
    }


    private void deleteBlogPost(BlogItemModel blogItem) {
        // Delete the blog from Firebase
        if (blogItem != null) {
            String postId = blogItem.getPostId();
            if (postId != null) {
                databaseReference.child(postId).removeValue()
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(ArticleActivity.this, "Blog deleted successfully", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(ArticleActivity.this, "Failed to delete blog", Toast.LENGTH_SHORT).show();
                        });
            }
        }
    }
}
