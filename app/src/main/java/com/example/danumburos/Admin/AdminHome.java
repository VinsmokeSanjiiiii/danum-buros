package com.example.danumburos.Admin;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.danumburos.Client.HistoryActivity;
import com.example.danumburos.Client.Homepage;
import com.example.danumburos.Client.MessageActivity;
import com.example.danumburos.Client.ProfileActivity;
import com.example.danumburos.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class AdminHome extends AppCompatActivity {

    private DatabaseReference databaseReference;
    private TextView nameTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_home);
        nameTextView = findViewById(R.id.name);
        databaseReference = FirebaseDatabase.getInstance().getReference("users");
        fetchAdminStation();
        setupBottomNavigation(R.id.navigation_home);
    }
    private void fetchAdminStation() {
        String adminName = getIntent().getStringExtra("name");
        if (adminName != null) {
            databaseReference.orderByChild("name").equalTo(adminName).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    if (dataSnapshot.exists()) {
                        for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                            String station = userSnapshot.child("station").getValue(String.class);
                            if (station != null) {
                                nameTextView.setText(station);
                            } else {
                                Toast.makeText(AdminHome.this, "Station not found", Toast.LENGTH_SHORT).show();
                            }
                        }
                    } else {
                        Toast.makeText(AdminHome.this, "Admin data not found", Toast.LENGTH_SHORT).show();
                    }
                }
                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    Toast.makeText(AdminHome.this, "Database error: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
    private void setupBottomNavigation(int selectedItemId) {
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        if (bottomNavigationView == null) {
            Log.e("Homepage", "BottomNavigationView is null. Check your layout file.");
            return;
        }
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == selectedItemId) {
                return true;
            }
            Intent intent = null;
            if (itemId == R.id.navigation_history) {
                intent = new Intent(this, AdminHistory.class);
            } else if (itemId == R.id.navigation_home) {
                intent = new Intent(this, AdminHome.class);
            } else if (itemId == R.id.navigation_message) {
                intent = new Intent(this, AdminMessage.class);
            } else if (itemId == R.id.navigation_profile) {
                intent = new Intent(this, AdminProfile.class);
            }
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
    @Override
    protected void onResume() {
        super.onResume();
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.navigation_home);
    }
}
