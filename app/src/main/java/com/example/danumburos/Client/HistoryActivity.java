package com.example.danumburos.Client;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.danumburos.CustomClass.Order;
import com.example.danumburos.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {
    private ArrayList<Order> orderList;
    private ArrayAdapter<Order> adapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        ListView listView = findViewById(R.id.ordersListView);
        orderList = new ArrayList<>();
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("orders");
        adapter = new ArrayAdapter<Order>(this, android.R.layout.simple_list_item_1, orderList) {
            @NonNull
            @Override
            public View getView(int position, View convertView, @NonNull ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView textView = view.findViewById(android.R.id.text1);
                textView.setText(orderList.get(position).getDate() + " ORDER HAS BEEN PLACED");
                return view;
            }
        };
        listView.setAdapter(adapter);
        fetchUserOrders();
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Order selectedOrder = orderList.get(position);
            showOrderDetails(selectedOrder);
        });
        setupBottomNavigation(R.id.navigation_history);
    }
    private void fetchUserOrders() {
        String loggedInUserName = getSharedPreferences("UserPrefs", MODE_PRIVATE).getString("loggedInUserName", "");
        if (loggedInUserName.isEmpty()) {
            Toast.makeText(this, "No user logged in", Toast.LENGTH_SHORT).show();
            return;
        }
        DatabaseReference ordersRef = FirebaseDatabase.getInstance().getReference("orders");
        ordersRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                orderList.clear();
                for (DataSnapshot stationSnapshot : dataSnapshot.getChildren()) {
                    for (DataSnapshot orderSnapshot : stationSnapshot.getChildren()) {
                        Order order = orderSnapshot.getValue(Order.class);
                        if (order != null && order.getName().equals(loggedInUserName)) {
                            Log.d("OrderData", "Order: " + order.getOrder_id() + ", Item1: " + order.getItem_1());
                            orderList.add(order);
                        }
                    }
                }
                sortOrderListByDate();
                adapter.notifyDataSetChanged();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(HistoryActivity.this, "Database error: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void sortOrderListByDate() {
        orderList.sort(new Comparator<>() {
            final SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy hh:mm a", Locale.getDefault());
            @Override
            public int compare(Order o1, Order o2) {
                try {
                    Date date1 = dateFormat.parse(o1.getDate());
                    Date date2 = dateFormat.parse(o2.getDate());
                    assert date2 != null;
                    return date2.compareTo(date1);
                } catch (ParseException e) {
                    e.printStackTrace();
                }
                return 0;
            }
        });
    }
    private void showOrderDetails(Order order) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.order_detail, null);
        TextView detailOrderDate = dialogView.findViewById(R.id.detailOrderDate);
        TextView detailItem1 = dialogView.findViewById(R.id.detailItem1);
        TextView detailItem2 = dialogView.findViewById(R.id.detailItem2);
        TextView detailItem3 = dialogView.findViewById(R.id.detailItem3);
        TextView detailDate = dialogView.findViewById(R.id.detailDate);
        TextView detailStatus = dialogView.findViewById(R.id.detailStatus);
        TextView detailMop = dialogView.findViewById(R.id.detailMop);
        TextView detailTotalPrice = dialogView.findViewById(R.id.detailTotalPrice);
        detailOrderDate.setText(order.getDate());
        detailItem1.setText("Item 1: " + order.getItem_1() + " pcs");
        detailItem2.setText("Item 2: " + order.getItem_2() + " pcs");
        detailItem3.setText("Item 3: " + order.getItem_3() + " pcs");
        detailDate.setText("Order placed at: " + order.getDate());
        detailStatus.setText("Status: " + order.getStatus());
        detailMop.setText("Mode of Payment: " + order.getMop());
        detailTotalPrice.setText("Total Price: " + order.getTotal_price());
        builder.setView(dialogView);
        builder.setPositiveButton("OK", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
    private void setupBottomNavigation(int selectedItemId) {
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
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
        bottomNavigationView.setSelectedItemId(R.id.navigation_history);
    }
}