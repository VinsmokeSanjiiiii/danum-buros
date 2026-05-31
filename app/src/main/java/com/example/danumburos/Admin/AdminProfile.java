package com.example.danumburos.Admin;

import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.support.annotation.Nullable;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.example.danumburos.Client.HistoryActivity;
import com.example.danumburos.Client.Homepage;
import com.example.danumburos.Client.MessageActivity;
import com.example.danumburos.Client.ProfileActivity;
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
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class AdminProfile extends AppCompatActivity {

    private EditText stationEditText, addressEditText, contactNumberEditText;
    private ImageView qrCodeImageView;
    private DatabaseReference databaseReference;
    private String userName;
    private String userId;
    private SharedPreferences sharedPreferences;
    private static final int PICK_IMAGE_REQUEST = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_profile);
        stationEditText = findViewById(R.id.stationEditText);
        addressEditText = findViewById(R.id.addressEditText);
        contactNumberEditText = findViewById(R.id.contactNumberEditText);
        qrCodeImageView = findViewById(R.id.qrCodeImageView);
        Button saveButton = findViewById(R.id.saveButton);
        Button logoutButton = findViewById(R.id.logoutButton);
        Button uploadQRButton = findViewById(R.id.uploadQRButton);
        StorageReference storageReference = FirebaseStorage.getInstance().getReference("qrcodes");
        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String loggedInUserName = sharedPreferences.getString("loggedInUserName", "");
        if (loggedInUserName.isEmpty()) {
            Toast.makeText(this, "No user logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        qrCodeImageView.setOnClickListener(v -> {
            if (qrCodeImageView.getDrawable() != null) {
                Bitmap bitmap = ((BitmapDrawable) qrCodeImageView.getDrawable()).getBitmap();
                showEnlargedQRCode(bitmap);
            }
        });
        userName = loggedInUserName;
        setupBottomNavigation(R.id.navigation_profile);
        databaseReference = FirebaseDatabase.getInstance().getReference("users");
        fetchUserData();
        saveButton.setOnClickListener(v -> saveUserData());
        logoutButton.setOnClickListener(v -> showLogoutConfirmationDialog());
        uploadQRButton.setOnClickListener(v -> pickImage());
    }
    private void showEnlargedQRCode(Bitmap bitmap) {
        Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen);
        dialog.setContentView(R.layout.dialog_qr_code);
        ImageView enlargedQrCodeImageView = dialog.findViewById(R.id.enlargedQrCodeImageView);
        enlargedQrCodeImageView.setImageBitmap(bitmap);
        View dialogView = dialog.findViewById(R.id.dialogRootView);
        dialogView.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                int[] location = new int[2];
                enlargedQrCodeImageView.getLocationOnScreen(location);
                int x = (int) event.getRawX();
                int y = (int) event.getRawY();
                if (x < location[0] || x > location[0] + enlargedQrCodeImageView.getWidth() ||
                        y < location[1] || y > location[1] + enlargedQrCodeImageView.getHeight()) {
                    dialog.dismiss();
                }
            }
            return true;
        });
        dialog.show();
    }
    private void pickImage() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            uploadImageToFirebase(imageUri);
        }
    }
    private void uploadImageToFirebase(Uri imageUri) {
        try {
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
            qrCodeImageView.setImageBitmap(bitmap);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos);
            byte[] byteArray = baos.toByteArray();
            String encodedImage = Base64.encodeToString(byteArray, Base64.DEFAULT);
            if (userId != null) {
                DatabaseReference userRef = databaseReference.child(userId);
                userRef.child("qrCode").setValue(encodedImage)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(AdminProfile.this, "QR Code uploaded successfully", Toast.LENGTH_SHORT).show();
                            updateUploadButtonText(true);
                            qrCodeImageView.setVisibility(View.VISIBLE);
                            TextView clickTextView = findViewById(R.id.clickTextView);
                            clickTextView.setVisibility(View.VISIBLE);
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(AdminProfile.this, "Error uploading QR code", Toast.LENGTH_SHORT).show();
                        });
            }
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(AdminProfile.this, "Error uploading image", Toast.LENGTH_SHORT).show();
        }
    }
    private void updateUploadButtonText(boolean isUploaded) {
        Button uploadQRButton = findViewById(R.id.uploadQRButton);
        if (isUploaded) {
            uploadQRButton.setText("UPDATE QR CODE");
        } else {
            uploadQRButton.setText("UPLOAD QR CODE");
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
    @androidx.annotation.Nullable
    private Intent getIntent(int itemId) {
        Intent intent = null;
        if (itemId == R.id.navigation_history) {
            intent = new Intent(this, AdminHistory.class);
        } else if (itemId == R.id.navigation_home) {
            intent = new Intent(this, AdminHome.class);
        } else if (itemId == R.id.navigation_message) {
            intent = new Intent(this, AdminMessage.class);
        } else if (itemId == R.id.navigation_profile) {
            intent = new Intent(this, AdminProfile.class);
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
    private void fetchUserData() {
        Query query = databaseReference.orderByChild("name").equalTo(userName);
        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                        User user = userSnapshot.getValue(User.class);
                        if (user != null) {
                            stationEditText.setText(user.getStation());
                            addressEditText.setText(user.getAddress());
                            contactNumberEditText.setText(user.getContactNumber());
                            userId = userSnapshot.getKey();
                            if (user.getQrCode() != null && !user.getQrCode().isEmpty()) {
                                byte[] decodedString = Base64.decode(user.getQrCode(), Base64.DEFAULT);
                                Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                                qrCodeImageView.setImageBitmap(decodedByte);
                                qrCodeImageView.setVisibility(View.VISIBLE);
                                TextView clickTextView = findViewById(R.id.clickTextView);
                                clickTextView.setVisibility(View.VISIBLE);
                                updateUploadButtonText(true);
                            } else {
                                updateUploadButtonText(false);
                            }
                            break;
                        }
                    }
                } else {
                    Toast.makeText(AdminProfile.this, "No user found with that name", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(AdminProfile.this, "Failed to fetch user data: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void saveUserData() {
        String station = stationEditText.getText().toString().trim();
        String address = addressEditText.getText().toString().trim();
        String contactNumber = contactNumberEditText.getText().toString().trim();
        if (TextUtils.isEmpty(station)) {
            stationEditText.setError("Station cannot be blank");
            stationEditText.requestFocus();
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
        updateUserDataInFirebase(station, contactNumber, address);
    }
    private void updateUserDataInFirebase(String station, String contactNumber, String address) {
        if (userId != null) {
            DatabaseReference userRef = databaseReference.child(userId);
            userRef.child("station").setValue(station);
            userRef.child("contactNumber").setValue(contactNumber);
            userRef.child("address").setValue(address);
            Toast.makeText(AdminProfile.this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
        }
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
                    Intent intent = new Intent(AdminProfile.this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton(android.R.string.no, null)
                .show();
    }
}