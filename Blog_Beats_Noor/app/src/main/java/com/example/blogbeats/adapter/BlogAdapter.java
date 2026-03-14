package com.example.blogbeats.adapter;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.blogbeats.Model.BlogItemModel;
import com.example.blogbeats.R;
import com.example.blogbeats.ReadMoreActivity;
import com.example.blogbeats.databinding.BlogItemBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser ;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.List;

public class BlogAdapter extends RecyclerView.Adapter<BlogAdapter.BlogViewHolder> {

    private final List<BlogItemModel> items;
    private final DatabaseReference databaseReference;
    private final FirebaseUser  currentUser ;

    public BlogAdapter(List<BlogItemModel> items) {
        this.items = items;
        this.databaseReference = FirebaseDatabase.getInstance("https://blog-beats-e7812-default-rtdb.asia-southeast1.firebasedatabase.app").getReference();
        this.currentUser  = FirebaseAuth.getInstance().getCurrentUser ();
    }

    @NonNull
    @Override
    public BlogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        BlogItemBinding binding = BlogItemBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new BlogViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull BlogViewHolder holder, int position) {
        BlogItemModel blogItem = items.get(position);
        holder.bind(blogItem);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void updateData(List<BlogItemModel> savedBlogArticles) {
        items.clear();
        items.addAll(savedBlogArticles);
        notifyDataSetChanged();
    }

    public class BlogViewHolder extends RecyclerView.ViewHolder {
        private final BlogItemBinding binding;

        public BlogViewHolder(BlogItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        // Inside the BlogViewHolder class

        public void bind(BlogItemModel blogItemModel) {
            String postId = blogItemModel.getPostId();

            if (postId == null || postId.isEmpty()) {
                Log.e("BlogAdapter", "Post ID is null or empty for blog item: " + blogItemModel.getHeading());
                return;  // Exit early if postId is null
            }

            // Set the blog details in the UI components
            binding.heading.setText(blogItemModel.getHeading());
            String profileImageUrl = blogItemModel.getProfileImage();
            if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
                Glide.with(binding.profile.getContext())
                        .load(profileImageUrl)
                        .into(binding.profile);
            } else {
                Glide.with(binding.profile.getContext())
                        .load(R.drawable.logo_image)  // Default image if profileImageUrl is null
                        .into(binding.profile);
            }

            binding.userName.setText(blogItemModel.getUserName());
            binding.date.setText(blogItemModel.getDate());
            binding.post.setText(blogItemModel.getPost());
            binding.likeCount.setText(String.valueOf(blogItemModel.getLikeCount()));


            // Handle item click to navigate to ReadMoreActivity
            itemView.setOnClickListener(v -> {
                Intent intent = new Intent(binding.getRoot().getContext(), ReadMoreActivity.class);
                intent.putExtra("blogItem", blogItemModel); // Pass the blog item to the ReadMoreActivity
                binding.getRoot().getContext().startActivity(intent);
            });

            // Check and update the saved and liked states
            updateSavedAndLikedStates(postId, blogItemModel);

            // Handle Like Button Click
            binding.likeCountBtn.setOnClickListener(view -> {
                if (currentUser  != null) {
                    handleLikeButtonClicked(postId, blogItemModel);
                } else {
                    Toast.makeText(itemView.getContext(), "You have to login first", Toast.LENGTH_SHORT).show();
                }
            });

            // Handle Save Button Click
            binding.postSaveBtn.setOnClickListener(view -> {
                if (currentUser  != null) {
                    handleSavedButtonClicked(postId, blogItemModel, binding);
                } else {
                    Toast.makeText(itemView.getContext(), "You have to login first", Toast.LENGTH_SHORT).show();
                }
            });
        }

        private void updateSavedAndLikedStates(String postId, BlogItemModel blogItemModel) {
            if (currentUser  == null) return;

            // Check if the blog is saved
            DatabaseReference postSaveReference = databaseReference.child("users").child(currentUser .getUid()).child("saveBlogPosts").child(postId);
            postSaveReference.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot snapshot) {
                    blogItemModel.setSaved(snapshot.exists());
                    binding.postSaveBtn.setImageResource(blogItemModel.isSaved() ? R.drawable.redsaved : R.drawable.bookmark);
                }

                @Override
                public void onCancelled(DatabaseError error) {
                    Log.e("FirebaseError", "Error checking save status: " + error.getMessage());
                }
            });

            // Check if the blog is liked
            DatabaseReference postLikeReference = databaseReference.child("blogs").child(postId).child("likes").child(currentUser .getUid());
            postLikeReference.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot snapshot) {
                    boolean isLiked = snapshot.exists();
                    if (isLiked) {
                        blogItemModel.getLikedBy().add(currentUser .getUid());
                    } else {
                        blogItemModel.getLikedBy().remove(currentUser .getUid());
                    }
                    updateLikeButtonImage(isLiked);
                }

                @Override
                public void onCancelled(DatabaseError error) {
                    Log.e("FirebaseError", "Error checking like status: " + error.getMessage());
                }
            });
        }

        private void handleLikeButtonClicked(String postId, BlogItemModel blogItemModel) {
            DatabaseReference postLikeReference = databaseReference.child("blogs").child(postId).child("likes");
            if (currentUser != null) {
                postLikeReference.child(currentUser.getUid()).addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        boolean isLiked = snapshot.exists();
                        if (isLiked) {
                            // User already liked the post, so remove the like
                            postLikeReference.child(currentUser.getUid()).removeValue().addOnCompleteListener(task -> {
                                if (task.isSuccessful()) {
                                    blogItemModel.getLikedBy().remove(currentUser.getUid());
                                    updateLikeButtonImage(false);
                                    updateLikeCount(blogItemModel, postId, -1); // Decrease like count
                                }
                            });
                        } else {
                            // User has not liked the post yet, so add the like
                            postLikeReference.child(currentUser.getUid()).setValue(true).addOnCompleteListener(task -> {
                                if (task.isSuccessful()) {
                                    blogItemModel.getLikedBy().add(currentUser.getUid());
                                    updateLikeButtonImage(true);
                                    updateLikeCount(blogItemModel, postId, 1); // Increase like count
                                }
                            });
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e("LikeCheck", "Error checking like status", error.toException());
                    }
                });
            }
        }
        
        private void updateLikeButtonImage(boolean liked) {
            binding.likeCountBtn.setImageResource(liked ? R.drawable.love : R.drawable.heart);
        }

        private void updateLikeCount(BlogItemModel blogItemModel, String postId, int increment) {
            int newLikeCount = blogItemModel.getLikeCount() + increment;
            blogItemModel.setLikeCount(newLikeCount);

            // Update the like count in the database
            databaseReference.child("blogs").child(postId).child("likeCount").setValue(newLikeCount)
                    .addOnSuccessListener(aVoid -> {
                        // Optionally, you can log success or update UI here
                        Log.d("LikeCountUpdate", "Like count updated successfully to: " + newLikeCount);
                    })
                    .addOnFailureListener(e -> {
                        Log.e("LikeCountUpdate", "Failed to update like count", e);
                    });

            // Update the UI immediately
            binding.likeCount.setText(String.valueOf(newLikeCount));
        }

        private void handleSavedButtonClicked(String postId, BlogItemModel blogItemModel, BlogItemBinding binding) {
            if (currentUser  == null) return;

            DatabaseReference userReference = databaseReference.child("users").child(currentUser .getUid());

            userReference.child("saveBlogPosts").child(postId).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        userReference.child("saveBlogPosts").child(postId).removeValue()
                                .addOnSuccessListener(aVoid -> {
                                    blogItemModel.setSaved(false);
                                    binding.postSaveBtn.setImageResource(R.drawable.bookmark);
                                    Toast.makeText(binding.getRoot().getContext(), "Blog Unsaved", Toast.LENGTH_SHORT).show();
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(binding.getRoot().getContext(), "Failed to unsave the blog", Toast.LENGTH_SHORT).show();
                                });
                    } else {
                        userReference.child("saveBlogPosts").child(postId).setValue(true)
                                .addOnSuccessListener(aVoid -> {
                                    blogItemModel.setSaved(true);
                                    binding.postSaveBtn.setImageResource(R.drawable.redsaved);
                                    Toast.makeText(binding.getRoot().getContext(), "Blog Saved", Toast.LENGTH_SHORT).show();
                                })

                                .addOnFailureListener(e -> {
                                    Toast.makeText(binding.getRoot().getContext(), "Failed to save the blog", Toast.LENGTH_SHORT).show();
                                });
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e("FirebaseError", "Error saving blog post: " + error.getMessage());
                }
            });
        }
    }
}
