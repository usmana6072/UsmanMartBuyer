package com.techtitans.usman.usmanmartbuyer;

import android.annotation.SuppressLint;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.techtitans.usman.usmanmartbuyer.databinding.ActivityOrderDetailsBinding;
import com.techtitans.usman.usmanmartbuyer.models.OrderModel;
import com.techtitans.usman.usmanmartbuyer.recyclerViewAdapters.OrdersPageAdapter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OrderDetailsActivity extends AppCompatActivity {

    FirebaseDatabase database=FirebaseDatabase.getInstance();
    FirebaseFirestore firestore=FirebaseFirestore.getInstance();
    FirebaseAuth auth=FirebaseAuth.getInstance();
    ArrayList<OrderModel> orders=new ArrayList<>();
    OrdersPageAdapter adapter;

    ActivityOrderDetailsBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding= ActivityOrderDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        adapter=new OrdersPageAdapter(orders,this);
        binding.recyclerViewOrders.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewOrders.setAdapter(adapter);

        loadOrders();
    }

    @SuppressLint("NotifyDataSetChanged")
    private void loadOrders() {
        Query query = firestore.collection("orders")
                .whereEqualTo("buyerId", auth.getUid());
        query.get().addOnSuccessListener(queryDocumentSnapshots -> {

            if (!queryDocumentSnapshots.isEmpty()) {

                orders.clear();
                for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                    OrderModel order = document.toObject(OrderModel.class);
                    orders.add(order);
                }

            }
            Collections.sort(orders);
            adapter.notifyDataSetChanged();
        });

    }
}