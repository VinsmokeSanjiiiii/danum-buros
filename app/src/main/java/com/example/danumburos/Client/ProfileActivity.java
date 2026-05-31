package com.example.danumburos.Client;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.danumburos.CustomClass.User;
import com.example.danumburos.LoginActivity;
import com.example.danumburos.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

public class ProfileActivity extends AppCompatActivity {
    private EditText nameEditText, usernameEditText, contactNumberEditText;
    private DatabaseReference databaseReference;
    private String userName;
    private String userId;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        nameEditText = findViewById(R.id.nameEditText);
        usernameEditText = findViewById(R.id.usernameEditText);
        contactNumberEditText = findViewById(R.id.contactNumberEditText);
        Button saveButton = findViewById(R.id.saveButton);
        Button logoutButton = findViewById(R.id.logoutButton);
        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String loggedInUserName = sharedPreferences.getString("loggedInUserName", "");
        if (loggedInUserName.isEmpty()) {
            Toast.makeText(this, "No user logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        userName = loggedInUserName;
        setupBottomNavigation(R.id.navigation_profile);
        databaseReference = FirebaseDatabase.getInstance().getReference("users");
        fetchUserData();
        saveButton.setOnClickListener(v -> saveUserData());
        logoutButton.setOnClickListener(v -> showLogoutConfirmationDialog());
    }
    private void fetchUserData() {
        Query query = databaseReference.orderByChild("name").equalTo(userName);
        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                        User user = userSnapshot.getValue(User.class);
                        if (user != null) {
                            nameEditText.setText(user.getName());
                            contactNumberEditText.setText(user.getContactNumber());
                            if (user.getUsername() != null) {
                                usernameEditText.setText(user.getUsername());
                            }
                            userId = userSnapshot.getKey();
                            break;
                        }
                    }
                } else {
                    Toast.makeText(ProfileActivity.this, "No user found with that name", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(ProfileActivity.this, "Failed to fetch user data: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void saveUserData() {
        String name = nameEditText.getText().toString().trim();
        String username = usernameEditText.getText().toString().trim();
        String contactNumber = contactNumberEditText.getText().toString().trim();
        if (TextUtils.isEmpty(name)) {
            nameEditText.setError("Name cannot be blank");
            nameEditText.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(contactNumber)) {
            contactNumberEditText.setError("Contact number cannot be blank");
            contactNumberEditText.requestFocus();
            return;
        }
        if (contactNumber.length() != 11) {
            contactNumberEditText.setError("Contact number should be 11 digits");
            contactNumberEditText.requestFocus();
            return;
        }
        if (!TextUtils.isEmpty(username)) {
            checkUsernameAvailability(username, name, contactNumber);
        } else {
            updateUserDataInFirebase(name, contactNumber);
        }
    }
    private void checkUsernameAvailability(String username, String name, String contactNumber) {
        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("users");
        usersRef.orderByChild("username").equalTo(username).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                boolean usernameExists = false;
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    User user = snapshot.getValue(User.class);
                    if (user != null && !user.getId().equals(userId)) {
                        usernameExists = true;
                        break;
                    }
                }
                if (usernameExists) {
                    usernameEditText.setError("Username already taken");
                    usernameEditText.requestFocus();
                } else {
                    updateUserDataInFirebase(name, contactNumber, username);
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(ProfileActivity.this, "Database error: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void updateUserDataInFirebase(String name, String contactNumber) {
        if (userId != null) {
            DatabaseReference userRef = databaseReference.child(userId);
            userRef.child("name").setValue(name);
            userRef.child("contactNumber").setValue(contactNumber);
            Toast.makeText(ProfileActivity.this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
        }
    }
    private void updateUserDataInFirebase(String name, String contactNumber, String username) {
        if (userId != null) {
            DatabaseReference userRef = databaseReference.child(userId);
            userRef.child("name").setValue(name);
            userRef.child("contactNumber").setValue(contactNumber);
            userRef.child("username").setValue(username);
            Toast.makeText(ProfileActivity.this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
        }
    }
    private void setupBottomNavigation(int selectedItemId) {
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == selectedItemId) {
                return true;
            }
            Intent intent = getIntent(itemId);
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
        bottomNavigationView.setSelectedItemId(selectedItemId);
    }
    @Nullable
    private Intent getIntent(int itemId) {
        Intent intent = null;
        if (itemId == R.id.navigation_history) {
            intent = new Intent(this, HistoryActivity.class);
        } else if (itemId == R.id.navigation_home) {
            intent = new Intent(this, Homepage.class);
        } else if (itemId == R.id.navigation_message) {
            intent = new Intent(this, MessageActivity.class);
        } else if (itemId == R.id.navigation_profile) {
            intent = new Intent(this, ProfileActivity.class);
            intent.putExtra("name", userName);
        }
        return intent;
    }
    @Override
    protected void onResume() {
        super.onResume();
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.navigation_profile);
    }
    private void showLogoutConfirmationDialog() {
        if (sharedPreferences == null) {
            Log.e("ProfileActivity", "sharedPreferences is null when trying to logout.");
            Toast.makeText(this, "Session error: Unable to logout.", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton(android.R.string.yes, (dialog, which) -> {
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.remove("loggedInUserName");
                    editor.apply();
                    Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton(android.R.string.no, null)
                .show();
    }
}