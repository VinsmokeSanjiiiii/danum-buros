package com.example.danumburos.Client;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.example.danumburos.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Homepage extends AppCompatActivity {
    private SharedPreferences sharedPreferences;
    private DatabaseReference databaseReference;
    private EditText editAddress;
    private TextView valueTextView, valueTextView2, valueTextView3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_homepage);
        Spinner spinner = findViewById(R.id.spinner);
        editAddress = findViewById(R.id.editAddress);
        CheckBox fetchCheckbox = findViewById(R.id.fetch);
        Button minusButton = findViewById(R.id.minusButton);
        Button plusButton = findViewById(R.id.plusButton);
        valueTextView = findViewById(R.id.valueTextView);
        Button minusButton2 = findViewById(R.id.minusButton2);
        Button plusButton2 = findViewById(R.id.plusButton2);
        valueTextView2 = findViewById(R.id.valueTextView2);
        Button minusButton3 = findViewById(R.id.minusButton3);
        Button plusButton3 = findViewById(R.id.plusButton3);
        valueTextView3 = findViewById(R.id.valueTextView3);
        Button gcashButton = findViewById(R.id.gcash);
        Button cod = findViewById(R.id.cod);
        gcashButton.setEnabled(false);
        cod.setEnabled(false);
        minusButton.setOnClickListener(v -> updateValue(valueTextView, false));
        plusButton.setOnClickListener(v -> updateValue(valueTextView, true));
        minusButton2.setOnClickListener(v -> updateValue(valueTextView2, false));
        plusButton2.setOnClickListener(v -> updateValue(valueTextView2, true));
        minusButton3.setOnClickListener(v -> updateValue(valueTextView3, false));
        plusButton3.setOnClickListener(v -> updateValue(valueTextView3, true));
        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        databaseReference = FirebaseDatabase.getInstance().getReference("users");
        setupBottomNavigation(R.id.navigation_home);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.items_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedItem = parent.getItemAtPosition(position).toString();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        fetchCheckbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                fetchUserAddress();
            }
        });
        editAddress.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                gcashButton.setEnabled(!s.toString().trim().isEmpty());
                boolean enabled = !s.toString().trim().isEmpty();
                cod.setEnabled(enabled);
            }
            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        gcashButton.setOnClickListener(v -> showOrderSummary());
        cod.setOnClickListener(v -> showCODOrderSummary());
    }
    private void showOrderSummary() {
        String address = editAddress.getText().toString().trim();
        int value1 = Integer.parseInt(valueTextView.getText().toString());
        int value2 = Integer.parseInt(valueTextView2.getText().toString());
        int value3 = Integer.parseInt(valueTextView3.getText().toString());
        if (value1 == 0 && value2 == 0 && value3 == 0) {
            Toast.makeText(Homepage.this, "Please select at least one item to proceed.", Toast.LENGTH_SHORT).show();
            return;
        }
        int totalAmount = (value1 + value2 + value3) * 25;
        String loggedInUserName = sharedPreferences.getString("loggedInUserName", "");
        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("users");
        Query userQuery = usersRef.orderByChild("name").equalTo(loggedInUserName);
        userQuery.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String contactNumber = null;
                    for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                        contactNumber = userSnapshot.child("contactNumber").getValue(String.class);
                        break;
                    }
                    SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy hh:mm a", Locale.getDefault());
                    String currentDateAndTime = sdf.format(new Date());
                    new AlertDialog.Builder(Homepage.this)
                            .setTitle("Review Your Order")
                            .setMessage(
                                    "Item 1: " + value1 + " pcs\n" +
                                            "Item 2: " + value2 + " pcs\n" +
                                            "Item 3: " + value3 + " pcs\n" +
                                            "Delivery Address: " + address + "\n" +
                                            "Contact Number: " + contactNumber + "\n" +
                                            "Date: " + currentDateAndTime + "\n" +
                                            "Total Amount: PHP " + totalAmount
                            )
                            .setPositiveButton("Confirm", (dialog, which) -> {
                                String selectedStation = ((Spinner) findViewById(R.id.spinner)).getSelectedItem().toString();
                                fetchQRCode(selectedStation, address, value1, value2, value3, totalAmount);
                            })
                            .setNegativeButton("Cancel", (dialog, which) -> {
                                dialog.dismiss();
                            })
                            .show();
                } else {
                    Toast.makeText(Homepage.this, "User data not found", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(Homepage.this, "Database error: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void fetchQRCode(String selectedStation, String address, int value1, int value2, int value3, int totalAmount) {
        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("users");
        Query query = usersRef.orderByChild("station").equalTo(selectedStation);
        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                        String qrCode = userSnapshot.child("qrCode").getValue(String.class);
                        if (qrCode != null) {
                            showQRCodeDialog(qrCode, address, value1, value2, value3, totalAmount, selectedStation);
                        } else {
                            Toast.makeText(Homepage.this, "QR Code not found", Toast.LENGTH_SHORT).show();
                        }
                        return;
                    }
                } else {
                    Toast.makeText(Homepage.this, "Station data not found", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(Homepage.this, "Database error: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void showQRCodeDialog(String qrCode, String address, int value1, int value2, int value3, int totalAmount, String selectedStation) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Scan QR Code");
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_qr_code, null);
        ImageView imageView = dialogView.findViewById(R.id.enlargedQrCodeImageView);
        Bitmap bitmap = BitmapFactory.decodeResource(getResources(), R.drawable.clock);
        imageView.setImageBitmap(bitmap);
        builder.setView(dialogView);
        builder.setPositiveButton("Confirm Payment", (dialog, which) -> {
            saveOrderDetails(address, value1, value2, value3, totalAmount, selectedStation);
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> {
            dialog.dismiss();
        });
        builder.show();
    }
    private void saveOrderDetails(String address, int value1, int value2, int value3, int totalAmount, String selectedStation) {
        String loggedInUserName = sharedPreferences.getString("loggedInUserName", "");
        String orderId = UUID.randomUUID().toString();
        int totalItems = value1 + value2 + value3;
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy hh:mm a", Locale.getDefault());
        String currentDateAndTime = sdf.format(new Date());
        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("users");
        Query userQuery = usersRef.orderByChild("name").equalTo(loggedInUserName);
        userQuery.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String contactNumber = null;
                    for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                        contactNumber = userSnapshot.child("contactNumber").getValue(String.class);
                        break;
                    }
                    if (contactNumber != null) {
                        DatabaseReference ordersRef = FirebaseDatabase.getInstance().getReference("orders").child(selectedStation).child(orderId);
                        Map<String, Object> orderDetails = new HashMap<>();
                        orderDetails.put("order_id", orderId);
                        orderDetails.put("item_1", value1);
                        orderDetails.put("item_2", value2);
                        orderDetails.put("item_3", value3);
                        orderDetails.put("total_items", totalItems);
                        orderDetails.put("total_price", "PHP " + totalAmount);
                        orderDetails.put("name", loggedInUserName);
                        orderDetails.put("address", address);
                        orderDetails.put("contact_number", contactNumber);
                        orderDetails.put("date", currentDateAndTime);
                        orderDetails.put("mop", "Gcash");
                        orderDetails.put("status", "pending");
                        ordersRef.setValue(orderDetails).addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                valueTextView.setText("0");
                                valueTextView2.setText("0");
                                valueTextView3.setText("0");
                                showFinalConfirmationDialog();
                            } else {
                                Toast.makeText(Homepage.this, "Failed to save order details", Toast.LENGTH_SHORT).show();
                            }
                        });
                    } else {
                        Toast.makeText(Homepage.this, "Contact number not found", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(Homepage.this, "User data not found", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(Homepage.this, "Database error: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void showFinalConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Order Successfully Placed")
                .setMessage("Thank you for using our service. Please check your history to view your order.")
                .setPositiveButton("OK", (dialog, which) -> {
                    dialog.dismiss();
                })
                .show();
    }
    private String fetchContactNumber(String loggedInUserName) {
        final String[] contactNumber = {null};
        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("users");
        Query userQuery = usersRef.orderByChild("name").equalTo(loggedInUserName);
        userQuery.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                        contactNumber[0] = userSnapshot.child("contactNumber").getValue(String.class);
                        Log.d("ContactNumber", "Fetched Contact Number: " + contactNumber[0]);
                        break;
                    }
                } else {
                    Log.d("ContactNumber", "User data not found");
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("ContactNumber", "Database error: " + databaseError.getMessage());
                Toast.makeText(Homepage.this, "Database error: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        return contactNumber[0] != null ? contactNumber[0] : "Not Available";
    }

    private void showCODOrderSummary() {
        String address = editAddress.getText().toString().trim();
        int value1 = Integer.parseInt(valueTextView.getText().toString());
        int value2 = Integer.parseInt(valueTextView2.getText().toString());
        int value3 = Integer.parseInt(valueTextView3.getText().toString());
        if (value1 == 0 && value2 == 0 && value3 == 0) {
            Toast.makeText(Homepage.this, "Please select at least one item to proceed.", Toast.LENGTH_SHORT).show();
            return;
        }
        int totalAmount = (value1 + value2 + value3) * 25;
        String loggedInUserName = sharedPreferences.getString("loggedInUserName", "");
        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("users");
        Query userQuery = usersRef.orderByChild("name").equalTo(loggedInUserName);
        userQuery.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String contactNumber = null;
                    for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                        contactNumber = userSnapshot.child("contactNumber").getValue(String.class);
                        break;
                    }
                    SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy hh:mm a", Locale.getDefault());
                    String currentDateAndTime = sdf.format(new Date());
                    new AlertDialog.Builder(Homepage.this)
                            .setTitle("Review Your Order")
                            .setMessage(
                                    "Item 1: " + value1 + " pcs\n" +
                                            "Item 2: " + value2 + " pcs\n" +
                                            "Item 3: " + value3 + " pcs\n" +
                                            "Delivery Address: " + address + "\n" +
                                            "Contact Number: " + contactNumber + "\n" +
                                            "Date: " + currentDateAndTime + "\n" +
                                            "Total Amount: PHP " + totalAmount
                            )
                            .setPositiveButton("Confirm", (dialog, which) -> {
                                String selectedStation = ((Spinner) findViewById(R.id.spinner)).getSelectedItem().toString();
                                saveCODOrderDetails(address, value1, value2, value3, totalAmount, selectedStation);
                            })
                            .setNegativeButton("Cancel", (dialog, which) -> {
                                dialog.dismiss();
                            })
                            .show();
                } else {
                    Toast.makeText(Homepage.this, "User data not found", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(Homepage.this, "Database error: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void saveCODOrderDetails(String address, int value1, int value2, int value3, int totalAmount, String selectedStation) {
        String loggedInUserName = sharedPreferences.getString("loggedInUserName", "");
        String orderId = UUID.randomUUID().toString();
        int totalItems = value1 + value2 + value3;
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy hh:mm a", Locale.getDefault());
        String currentDateAndTime = sdf.format(new Date());
        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("users");
        Query userQuery = usersRef.orderByChild("name").equalTo(loggedInUserName);
        userQuery.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String contactNumber = null;
                    for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                        contactNumber = userSnapshot.child("contactNumber").getValue(String.class);
                        break;
                    }
                    if (contactNumber != null) {
                        DatabaseReference ordersRef = FirebaseDatabase.getInstance().getReference("orders").child(selectedStation).child(orderId);
                        Map<String, Object> orderDetails = new HashMap<>();
                        orderDetails.put("order_id", orderId);
                        orderDetails.put("item_1", value1);
                        orderDetails.put("item_2", value2);
                        orderDetails.put("item_3", value3);
                        orderDetails.put("total_items", totalItems);
                        orderDetails.put("total_price", "PHP " + totalAmount);
                        orderDetails.put("name", loggedInUserName);
                        orderDetails.put("address", address);
                        orderDetails.put("contact_number", contactNumber);
                        orderDetails.put("date", currentDateAndTime);
                        orderDetails.put("mop", "COD");
                        orderDetails.put("status", "Pending");
                        ordersRef.setValue(orderDetails).addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                valueTextView.setText("0");
                                valueTextView2.setText("0");
                                valueTextView3.setText("0");
                                showCODFinalConfirmationDialog(totalAmount);
                            } else {
                                Toast.makeText(Homepage.this, "Failed to save order details", Toast.LENGTH_SHORT).show();
                            }
                        });
                    } else {
                        Toast.makeText(Homepage.this, "Contact number not found", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(Homepage.this, "User data not found", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(Homepage.this, "Database error: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void showCODFinalConfirmationDialog(int totalAmount) {
        new AlertDialog.Builder(this)
                .setTitle("Order Successfully Placed!")
                .setMessage("Thank you for using our service. Please prepare a total amount of PHP " + totalAmount + " for your payment.")
                .setPositiveButton("OK", (dialog, which) -> {
                    dialog.dismiss();
                })
                .show();
    }
    private void updateValue(TextView textView, boolean increment) {
        int currentValue = Integer.parseInt(textView.getText().toString());
        if (increment) {
            if (currentValue < 99) {
                textView.setText(String.valueOf(currentValue + 1));
            }
        } else {
            if (currentValue > 0) {
                textView.setText(String.valueOf(currentValue - 1));
            }
        }
    }

    private void fetchUserAddress() {
        String loggedInUserName = sharedPreferences.getString("loggedInUserName", "");
        if (loggedInUserName.isEmpty()) {
            Toast.makeText(this, "No user logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        Query query = databaseReference.orderByChild("name").equalTo(loggedInUserName);
        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                        String address = userSnapshot.child("address").getValue(String.class);
                        if (address != null) {
                            editAddress.setText(address);
                        } else {
                            Toast.makeText(Homepage.this, "Address not found", Toast.LENGTH_SHORT).show();
                        }
                        return;
                    }
                } else {
                    Toast.makeText(Homepage.this, "User data not found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(Homepage.this, "Database error: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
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
                intent = new Intent(this, HistoryActivity.class);
            } else if (itemId == R.id.navigation_home) {
                intent = new Intent(this, Homepage.class);
            } else if (itemId == R.id.navigation_message) {
                intent = new Intent(this, MessageActivity.class);
            } else if (itemId == R.id.navigation_profile) {
                intent = new Intent(this, ProfileActivity.class);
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
