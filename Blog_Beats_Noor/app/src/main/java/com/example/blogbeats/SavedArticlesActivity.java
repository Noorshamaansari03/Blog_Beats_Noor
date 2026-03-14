package com.example.blogbeats;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.blogbeats.Model.BlogItemModel;
import com.example.blogbeats.adapter.BlogAdapter;
import com.example.blogbeats.databinding.ActivitySavedArticlesBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class SavedArticlesActivity extends AppCompatActivity {

    private ActivitySavedArticlesBinding binding;
    private List<BlogItemModel> savedBlogArticles = new ArrayList<>();
    private BlogAdapter blogAdapter;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySavedArticlesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        auth = FirebaseAuth.getInstance();
        blogAdapter = new BlogAdapter(savedBlogArticles);
        binding.savedArticlesRecyclerview.setLayoutManager(new LinearLayoutManager(this));
        binding.savedArticlesRecyclerview.setAdapter(blogAdapter);

        String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
        if (userId != null) {
            FirebaseDatabase.getInstance("https://blog-beats-e7812-default-rtdb.asia-southeast1.firebasedatabase.app")
                    .getReference("users").child(userId).child("saveBlogPosts")
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                                String postId = postSnapshot.getKey();
                                Boolean isSaved = postSnapshot.getValue(Boolean.class);

                                if (postId != null && Boolean.TRUE.equals(isSaved)) {
                                    fetchBlogItem(postId);
                                }
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            // Handle any database errors here
                        }
                    });
        }

        binding.bckBtn.setOnClickListener(view -> finish());
    }

    private void fetchBlogItem(String postId) {
        DatabaseReference blogReference = FirebaseDatabase.getInstance("https://blog-beats-e7812-default-rtdb.asia-southeast1.firebasedatabase.app")
                .getReference("blogs").child(postId);

        blogReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                BlogItemModel blogItem = dataSnapshot.getValue(BlogItemModel.class);
                if (blogItem != null) {
                    savedBlogArticles.add(blogItem);
                    blogAdapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle errors here
            }
        });
    }
}

