package com.example.blogbeats;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.example.blogbeats.Model.BlogItemModel;
import com.example.blogbeats.databinding.ActivityReadMoreBinding;

public class ReadMoreActivity extends AppCompatActivity {

    private ActivityReadMoreBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityReadMoreBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.backButton.setOnClickListener(view -> finish());

        // Retrieve the BlogItemModel object from the intent
        BlogItemModel blog = getIntent().getParcelableExtra("blogItem");

        if (blog != null) {
            // Set the data in the views
            binding.titleText.setText(blog.getHeading());
            binding.userName.setText(blog.getUserName());
            binding.dte.setText(blog.getDate());
            binding.dlogDes.setText(blog.getPost());

            String userImageUrl = blog.getProfileImage();
            // Check if the image URL is valid before loading it into Glide
            if (userImageUrl != null && !userImageUrl.isEmpty()) {
                Glide.with(this)
                        .load(userImageUrl)
                        .apply(RequestOptions.circleCropTransform())
                        .into(binding.profileImg);
            } else {
                // If the URL is invalid, load a default image
                Glide.with(this)
                        .load(R.drawable.logo_image)  // Replace with a valid default image resource
                        .apply(RequestOptions.circleCropTransform())
                        .into(binding.profileImg);
            }
        } else {
            Toast.makeText(this, "Failed to load Blog", Toast.LENGTH_SHORT).show();
        }

        if (blog == null) {
            Log.e("ReadMoreActivity", "BlogItemModel is null!");
        } else {
            Log.d("ReadMoreActivity", "Received BlogItemModel: " + blog.toString());
        }

    }
}
