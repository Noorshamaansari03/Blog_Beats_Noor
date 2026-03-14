package com.example.blogbeats;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.example.blogbeats.Model.UserData;
import com.example.blogbeats.databinding.ActivitySignInAndRegistrationBinding;
import com.example.blogbeats.register.WelcomeActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

public class SignInAndRegistrationActivity extends AppCompatActivity {

    private ActivitySignInAndRegistrationBinding binding;
    private FirebaseAuth auth;
    private FirebaseDatabase database;
    private FirebaseStorage storage;
    private static final int PICK_IMAGE_REQUEST = 1;
    private Uri imageUri = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize Firebase authentication, database, and storage
        auth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance("https://blog-beats-e7812-default-rtdb.asia-southeast1.firebasedatabase.app"); // Replace with your Firebase URL
        storage = FirebaseStorage.getInstance();

        // Initialize view binding
        binding = ActivitySignInAndRegistrationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Get the action passed via Intent
        String action = getIntent().getStringExtra("action");

        // Check if the action is "login" or "register"
        if ("login".equals(action)) {
            setupLoginView();
        } else if ("register".equals(action)) {
            setupRegisterView();
        }
    }


    private void setupLoginView() {
        binding.loginEmailAddress.setVisibility(View.VISIBLE);
        binding.loginTextPassword.setVisibility(View.VISIBLE);
        binding.loginButton.setVisibility(View.VISIBLE);

        binding.registerbutton.setEnabled(false);
        binding.registerbutton.setAlpha(0.5f);

        binding.cardView.setVisibility(View.GONE);
        binding.registerEmail.setVisibility(View.GONE);
        binding.registerPassword.setVisibility(View.GONE);
        binding.registerName.setVisibility(View.GONE);

        binding.registerNewHere.setEnabled(false);
        binding.registerNewHere.setAlpha(0.5f);

        // Check if the user is already logged in
        if (auth.getCurrentUser() != null) {
            String userId = auth.getCurrentUser().getUid();
            addUserDatabaseListener(userId);
        }

        binding.loginButton.setOnClickListener(view -> {
            String loginEmail = binding.loginEmailAddress.getText().toString();
            String loginPassword = binding.loginTextPassword.getText().toString();

            if (loginEmail.isEmpty() || loginPassword.isEmpty()) {
                Toast.makeText(this, "Please fill all the details", Toast.LENGTH_SHORT).show();

            } else {
                auth.signInWithEmailAndPassword(loginEmail, loginPassword)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                FirebaseUser user = auth.getCurrentUser();

                                if (user.isEmailVerified()) {
                                    Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show();
                                    startActivity(new Intent(this, MainActivity.class));
                                    finish(); // Optionally finish this activity if you don't want to return to it
                                } else {
                                    Toast.makeText(this, "Please verify your email address.", Toast.LENGTH_SHORT).show();
                                    auth.signOut(); // Sign out the user if the email is not verified
                                }
                            } else {
                                Toast.makeText(this, "Login failed. Please enter correct details", Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        });
    }



    private void setupRegisterView() {
        binding.loginButton.setEnabled(false);
        binding.loginButton.setAlpha(0.5f);

        binding.registerbutton.setOnClickListener(view -> {
            String registerName = binding.registerName.getText().toString();
            String registerEmail = binding.registerEmail.getText().toString();
            String registerPassword = binding.registerPassword.getText().toString();

            if (registerName.isEmpty() || registerEmail.isEmpty() || registerPassword.isEmpty()) {
                Toast.makeText(this, "Please Fill All The Details", Toast.LENGTH_SHORT).show();
            } else {
                auth.createUserWithEmailAndPassword(registerEmail, registerPassword)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                String userId = auth.getCurrentUser().getUid();
                                sendVerificationEmail(auth.getCurrentUser()); // Send verification email
                                saveUserData(registerName, registerEmail, userId);
                                uploadImageToFirebaseStorage(userId); // Upload the image after user creation
                                Toast.makeText(this, "User Registered Successfully. Please verify your email.", Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(this, WelcomeActivity.class));
                                finish();

                                // Add a listener to observe real-time data changes
                                addUserDatabaseListener(userId);
                            } else {
                                Toast.makeText(this, "User Registration Failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        });

        binding.cardView.setOnClickListener(view -> {
            Intent intent = new Intent();
            intent.setType("image/*");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            startActivityForResult(Intent.createChooser(intent, "Select Image"), PICK_IMAGE_REQUEST);
        });
    }

    private void sendVerificationEmail(FirebaseUser user) {
        user.sendEmailVerification()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d("EmailVerification", "Verification email sent to " + user.getEmail());
                    } else {
                        Toast.makeText(this, "Failed to send verification email: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
    private void saveUserData(String name, String email, String userId) {
        UserData userData = new UserData(name, email, "");
        database.getReference("users")
                .child(userId)
                .setValue(userData)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d("FirebaseData", "User data saved successfully: " + userData);
                    } else {
                        Toast.makeText(this, "Failed to save user data", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void uploadImageToFirebaseStorage(String userId) {
        if (imageUri != null) {
            // Create a reference to Firebase Storage with a specific file path for the user
            StorageReference storageReference = storage.getReference("profile_image/" + userId + ".jpg");

            // Upload the image to Firebase Storage
            storageReference.putFile(imageUri)
                    .addOnSuccessListener(taskSnapshot -> {
                        // Retrieve the download URL after a successful upload
                        storageReference.getDownloadUrl()
                                .addOnSuccessListener(uri -> {
                                    String imageUrl = uri.toString(); // Get the image URL

                                    // Save the image URL to the user's Firebase database reference
                                    database.getReference("users")
                                            .child(userId)
                                            .child("profileImage") // Field to save the URL
                                            .setValue(imageUrl)
                                            .addOnCompleteListener(task -> {
                                                if (task.isSuccessful()) {
                                                    Toast.makeText(SignInAndRegistrationActivity.this, "Image Uploaded and URL Saved Successfully", Toast.LENGTH_SHORT).show();
                                                } else {
                                                    Toast.makeText(SignInAndRegistrationActivity.this, "Failed to save image URL", Toast.LENGTH_SHORT).show();
                                                }
                                            });
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(SignInAndRegistrationActivity.this, "Failed to get download URL: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                });
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(SignInAndRegistrationActivity.this, "Image Upload Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        } else {
            Toast.makeText(SignInAndRegistrationActivity.this, "No Image Selected", Toast.LENGTH_SHORT).show();
        }
    }



    private void addUserDatabaseListener(String userId) {
        // Add a real-time listener to track user data updates
        database.getReference("users").child(userId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        UserData userData = snapshot.getValue(UserData.class);
                        if (userData != null) {
                            binding.registerName.setText(userData.getName());
                            binding.registerEmail.setText(userData.getEmail());
                            Log.d("RealTimeData", "User data updated: " + userData);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(SignInAndRegistrationActivity.this, "Failed to load data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        Log.e("FirebaseError", "Database error: " + error.getMessage());
                    }
                });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            Glide.with(this)
                    .load(imageUri)
                    .apply(RequestOptions.circleCropTransform())
                    .into(binding.registerUserImage);
        }


    }
}
