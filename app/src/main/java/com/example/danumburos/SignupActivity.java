package com.example.danumburos;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.support.annotation.NonNull;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.danumburos.CustomClass.User;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class SignupActivity extends AppCompatActivity {

    private EditText nameEditText, addressEditText, contactNumberEditText, passwordEditText, confirmPasswordEditText;
    private ImageView showPasswordIcon, showConfirmPasswordIcon;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);
        nameEditText = findViewById(R.id.nameEditText);
        addressEditText = findViewById(R.id.addressEditText);
        contactNumberEditText = findViewById(R.id.contactNumberEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
        showPasswordIcon = findViewById(R.id.showPasswordIcon);
        showConfirmPasswordIcon = findViewById(R.id.showConfirmPasswordIcon);
        TextView clickTextView = findViewById(R.id.click);
        if (clickTextView != null) {
            clickTextView.setOnClickListener(v -> {
                Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
                startActivity(intent);
            });
        } else {
            Log.e("SignupActivity", "Unexpected error occurred.");
        }
        databaseReference = FirebaseDatabase.getInstance().getReference("users");
        showPasswordIcon.setOnClickListener(v -> togglePasswordVisibility(passwordEditText, showPasswordIcon));
        showConfirmPasswordIcon.setOnClickListener(v -> togglePasswordVisibility(confirmPasswordEditText, showConfirmPasswordIcon));
        findViewById(R.id.signupButton).setOnClickListener(v -> registerUser());
    }
    private void registerUser() {
        String name = nameEditText.getText().toString().trim();
        String address = addressEditText.getText().toString().trim();
        String contactNumber = contactNumberEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        String confirmPassword = confirmPasswordEditText.getText().toString().trim();

        if (name.isEmpty()) {
            nameEditText.setError("Name cannot be blank");
            nameEditText.requestFocus();
            return;
        }

        if (address.isEmpty()) {
            addressEditText.setError("Address cannot be blank");
            addressEditText.requestFocus();
            return;
        }

        if (contactNumber.isEmpty()) {
            contactNumberEditText.setError("Contact number cannot be blank");
            contactNumberEditText.requestFocus();
            return;
        }

        if (contactNumber.length() != 11) {
            contactNumberEditText.setError("Contact number should be 11 digits");
            contactNumberEditText.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            passwordEditText.setError("Password cannot be blank");
            passwordEditText.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            confirmPasswordEditText.setError("Passwords do not match");
            confirmPasswordEditText.requestFocus();
            return;
        }

        databaseReference.orderByChild("name").equalTo(name).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    nameEditText.setError("Name already exists");
                    nameEditText.requestFocus();
                } else {
                    databaseReference.orderByChild("contactNumber").equalTo(contactNumber).addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                            if (dataSnapshot.exists()) {
                                contactNumberEditText.setError("Contact number already exists");
                                contactNumberEditText.requestFocus();
                            } else {
                                String userId = databaseReference.push().getKey();
                                User user = new User(userId, name, address, contactNumber, password, null, false, null, null);
                                assert userId != null;
                                databaseReference.child(userId).setValue(user);
                                Toast.makeText(SignupActivity.this, "Success! Please login your account to continue.", Toast.LENGTH_SHORT).show();
                                new Handler().postDelayed(() -> {
                                    Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
                                    startActivity(intent);
                                }, 1500);
                            }
                        }
                        @Override
                        public void onCancelled(@NonNull DatabaseError databaseError) {
                            Toast.makeText(SignupActivity.this, "Database error: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(SignupActivity.this, "Database error: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void togglePasswordVisibility(EditText editText, ImageView imageView) {
        if (editText.getTransformationMethod() == PasswordTransformationMethod.getInstance()) {
            editText.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            imageView.setImageResource(R.drawable.show);
        } else {
            editText.setTransformationMethod(PasswordTransformationMethod.getInstance());
            imageView.setImageResource(R.drawable.hide);
        }
        editText.setSelection(editText.getText().length());
    }
}
