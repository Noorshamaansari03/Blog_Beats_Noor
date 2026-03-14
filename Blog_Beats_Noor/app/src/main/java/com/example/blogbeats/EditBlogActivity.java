package com.example.blogbeats;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.blogbeats.Model.BlogItemModel;
import com.example.blogbeats.databinding.ActivityEditBlogBinding;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class EditBlogActivity extends AppCompatActivity {

    private ActivityEditBlogBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEditBlogBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.bkbtn.setOnClickListener(view -> finish());

        // Get the BlogItemModel from the intent
        BlogItemModel blogItemModel = getIntent().getParcelableExtra("blogItem");

        // Ensure the blogItemModel is not null
        if (blogItemModel != null) {
            // Set the current values to the input fields
            binding.blogTitle.setText(blogItemModel.getHeading());
            binding.blogDescription.setText(blogItemModel.getPost());
        } else {
            // Handle the case when no BlogItemModel is passed
            Toast.makeText(this, "Error loading blog item.", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Set a listener for the save button
        binding.saveBtn.setOnClickListener(view -> {
            // Get text from the TextInputEditText directly
            String updatedTitle = binding.blogTitle.getText().toString().trim();
            String updatedDescription = binding.blogDescription.getText().toString().trim();

            // Ensure both fields are filled
            if (updatedTitle.isEmpty() || updatedDescription.isEmpty()) {
                Toast.makeText(EditBlogActivity.this, "Please fill all the fields", Toast.LENGTH_SHORT).show();
            } else {
                // Update the BlogItemModel with the new values
                if (blogItemModel != null) {
                    blogItemModel.setHeading(updatedTitle);
                    blogItemModel.setPost(updatedDescription);

                    // Call the function to update the data in Firebase
                    updateDataInFirebase(blogItemModel);
                }
            }
        });
    }

    private void updateDataInFirebase(BlogItemModel blogItemModel) {
        // Reference to Firebase database
        DatabaseReference databaseReference = FirebaseDatabase.getInstance("https://blog-beats-e7812-default-rtdb.asia-southeast1.firebasedatabase.app")
                .getReference("blogs");

        // Make sure we have the correct postId
        String postId = blogItemModel.getPostId();

        // Ensure postId is valid
        if (postId != null && !postId.isEmpty()) {
            // Update the blog in Firebase using the postId
            databaseReference.child(postId).setValue(blogItemModel)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(EditBlogActivity.this, "Blog updated successfully", Toast.LENGTH_SHORT).show();
                        finish(); // Close the activity after the update
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(EditBlogActivity.this, "Blog update unsuccessful", Toast.LENGTH_SHORT).show();
                    });
        } else {
            Toast.makeText(EditBlogActivity.this, "Invalid postId", Toast.LENGTH_SHORT).show();
        }
    }
}
