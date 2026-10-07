package com.techtitans.usman.usmanmartbuyer;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.squareup.picasso.Picasso;
import com.techtitans.usman.usmanmartbuyer.databinding.ActivityOrderDetailsBinding;
import com.techtitans.usman.usmanmartbuyer.databinding.DialogAddReviewBinding;
import com.techtitans.usman.usmanmartbuyer.models.OrderModel;
import com.techtitans.usman.usmanmartbuyer.databinding.ActivitySingleOrderDetailsBinding;
import com.techtitans.usman.usmanmartbuyer.models.Product;
import com.techtitans.usman.usmanmartbuyer.models.ReviewModel;

import java.text.SimpleDateFormat;
import java.util.Date;

public class SingleOrderDetails extends AppCompatActivity {

    ActivitySingleOrderDetailsBinding binding;
    FirebaseFirestore db;
    FirebaseDatabase database;
    FirebaseAuth auth;
    String storeId,type,processType;
    OrderModel order;
    Product product;
@Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding=ActivitySingleOrderDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        setSupportActionBar(binding.toolbar2);
        database=FirebaseDatabase.getInstance();
        auth=FirebaseAuth.getInstance();
        db=FirebaseFirestore.getInstance();
        order=getIntent().getParcelableExtra("order", OrderModel.class);
    getProduct();
    if(order!=null){
            binding.tvOrderId.setText("Order ID: " + order.getOrderId());
            binding.tvSellerId.setText("Seller ID: " + order.getSellerId());
            binding.tvBuyerId.setText("Buyer ID: " + order.getBuyerId());
            binding.tvProductId.setText("Product ID: " + order.getProductId());
            binding.tvPrice.setText("Price: " + order.getTotalPrice());
            SimpleDateFormat format = new SimpleDateFormat("YYYY-MM-DD");
            binding.tvDate.setText("Date: " + format.format(new Date(order.getCreatedAt())));
            binding.tvQuantity.setText("Quantity: " + order.getQuantity());
            binding.tvStatus.setText("Status: " + order.getOrderStatus());
            binding.tvAddress.setText(order.getShippingAddress());
            Picasso.get()
                    .load(order.getProductImage())
                    .placeholder(R.drawable.image)
                    .into(binding.ivMainImage);
        }

        binding.btnProcessOrder.setOnClickListener(e->{
            if(order.isReviewStatus())
                Toast.makeText(this, "You have already submitted review for this product", Toast.LENGTH_SHORT).show();
            else
                showAddReviewDialog();
        });

        binding.backArrow.setOnClickListener(e->{
            finish();
        });
    }

    private void getProduct(){
    database.getReference().child("products").child(order.getProductId()).addListenerForSingleValueEvent(new ValueEventListener() {
        @Override
        public void onDataChange(@NonNull DataSnapshot snapshot) {
            product=snapshot.getValue(Product.class);
        }

        @Override
        public void onCancelled(@NonNull DatabaseError error) {

        }
    });
    }

    private void showAddReviewDialog() {
        DialogAddReviewBinding dialogBinding = DialogAddReviewBinding.inflate(getLayoutInflater());

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogBinding.getRoot())
                .setTitle("Write a Review")
                .setPositiveButton("Submit", null) // set below to control dismiss behavior
                .setNegativeButton("Cancel", (d, which) -> d.dismiss())
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                float rating = dialogBinding.ratingBarInput.getRating();
                String text = dialogBinding.etReviewText.getText().toString().trim();

                if (rating == 0) {
                    Toast.makeText(this, "Please select a rating", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (text.isEmpty()) {
                    Toast.makeText(this, "Please write a review", Toast.LENGTH_SHORT).show();
                    return;
                }

                submitReview(rating, text);
                dialog.dismiss();
            });
        });

        dialog.show();
    }

    private void submitReview(float rating, String text) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        CollectionReference reviewsRef = FirebaseFirestore.getInstance()
                .collection("ProductReviews")
                .document(order.getProductId())
                .collection("reviews");

        String reviewId = reviewsRef.document().getId();

        ReviewModel review = new ReviewModel(
                reviewId,
                user.getUid(),
                user.getDisplayName() != null ? user.getDisplayName() : "Anonymous",
                user.getPhotoUrl() != null ? user.getPhotoUrl().toString() : "",
                text,
                rating,
                System.currentTimeMillis()
        );

        reviewsRef.document(reviewId)
                .set(review)
                .addOnSuccessListener(unused -> {
                    order.setReviewStatus(true);
                    updateProductAverageRating(review);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to submit review", Toast.LENGTH_SHORT).show());
    }

    private void updateProductAverageRating( ReviewModel model) {
        int totalReviews=product.getReviewCount()+1;
        float rating=product.getTotalRating()+model.getRating();
        float avg=rating/totalReviews;
        Product product1=new Product(product);
        product1.setTotalRating(rating);
        product1.setReviewCount(totalReviews);
        product1.setRating(avg);

        FirebaseDatabase.getInstance().getReference().child("products").child(product1.getProductId()).setValue(product1).addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void unused) {
                Toast.makeText(SingleOrderDetails.this, "Review Added Successfully", Toast.LENGTH_SHORT).show();
            }
        });

        db.collection("orders")
                .document(order.getOrderId())
                .update("reviewStatus", true)
                .addOnSuccessListener(unused -> {
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}