package com.example.danumburos;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.support.annotation.NonNull;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.danumburos.Admin.AdminHome;
import com.example.danumburos.Client.Homepage;
import com.example.danumburos.CustomClass.User;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class LoginActivity extends AppCompatActivity {

    private EditText nameEditText, passwordEditText;
    private Switch rememberMeSwitch;
    private ImageView showPasswordIcon;
    private DatabaseReference databaseReference;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        nameEditText = findViewById(R.id.nameEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        rememberMeSwitch = findViewById(R.id.rememberMeSwitch);
        showPasswordIcon = findViewById(R.id.showPasswordIcon);
        TextView clickTextView = findViewById(R.id.click);
        if (clickTextView != null) {
            clickTextView.setOnClickListener(v -> {
                Intent intent = new Intent(LoginActivity.this, SignupActivity.class);
                startActivity(intent);
            });
        } else {
            Log.e("SignupActivity", "TextView with id 'click' not found");
        }
        databaseReference = FirebaseDatabase.getInstance().getReference("users");
        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        loadPreferences();
        showPasswordIcon.setOnClickListener(v -> togglePasswordVisibility(passwordEditText, showPasswordIcon));
        findViewById(R.id.loginButton).setOnClickListener(v -> loginUser());
    }
    private void loadPreferences() {
        boolean rememberMe = sharedPreferences.getBoolean("rememberMe", false);
        rememberMeSwitch.setChecked(rememberMe);
        if (rememberMe) {
            String savedName = sharedPreferences.getString("name", "");
            String savedPassword = sharedPreferences.getString("password", "");
            nameEditText.setText(savedName);
            passwordEditText.setText(savedPassword);
        }
    }
    private void loginUser() {
        String name = nameEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        if (name.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Name and password cannot be blank", Toast.LENGTH_SHORT).show();
            return;
        }
        databaseReference.orderByChild("name").equalTo(name).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                        User user = userSnapshot.getValue(User.class);
                        assert user != null;
                        if (user.getPassword().equals(password)) {
                            if (rememberMeSwitch.isChecked()) {
                                savePreferences(name, password);
                            } else {
                                clearPreferences();
                            }
                            storeLoggedInUser(name);
                            // Log the isAdmin status for debugging
                            Log.d("LoginActivity", "User isAdmin: " + user.isAdmin());
                            // Check if the user is an admin
                            if (user.isAdmin()) {
                                // Redirect to Admin Activity
                                new Handler().postDelayed(() -> {
                                    Intent intent = new Intent(LoginActivity.this, AdminHome.class);
                                    intent.putExtra("name", name);
                                    startActivity(intent);
                                    finish(); // Optional: finish the current activity to prevent going back
                                }, 1500);
                            } else {
                                // Redirect to normal Homepage Activity
                                new Handler().postDelayed(() -> {
                                    Intent intent = new Intent(LoginActivity.this, Homepage.class);
                                    intent.putExtra("name", name);
                                    startActivity(intent);
                                    finish(); // Optional: finish the current activity to prevent going back
                                }, 1500);
                            }
                            return;
                        } else {
                            Toast.makeText(LoginActivity.this, "Incorrect password", Toast.LENGTH_SHORT).show();
                        }
                    }
                } else {
                    Toast.makeText(LoginActivity.this, "Account doesn't exist", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(LoginActivity.this, "Database error: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void storeLoggedInUser(String name) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("loggedInUserName", name);
        editor.apply();
    }
    private void savePreferences(String name, String password) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("rememberMe", true);
        editor.putString("name", name);
        editor.putString("password", password);
        editor.apply();
    }
    private void clearPreferences() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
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