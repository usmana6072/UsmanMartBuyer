package com.techtitans.usman.usmanmartbuyer;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firestore.v1.FirestoreGrpc;
import com.squareup.picasso.Picasso;
import com.techtitans.usman.usmanmartbuyer.databinding.ActivityProductDetailsBinding;
import com.techtitans.usman.usmanmartbuyer.databinding.DialogAddReviewBinding;
import com.techtitans.usman.usmanmartbuyer.models.Product;
import com.techtitans.usman.usmanmartbuyer.models.ReviewModel;
import com.techtitans.usman.usmanmartbuyer.recyclerViewAdapters.ReviewAdapter;

import java.util.List;
import java.util.Objects;

public class ProductDetailsActivity extends AppCompatActivity {

    ActivityProductDetailsBinding binding;
    FirebaseDatabase database;
    Product product;
    String storeId;
    ReviewAdapter reviewAdapter;
    int position =0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        database=FirebaseDatabase.getInstance();
        binding=ActivityProductDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        product=getIntent().getSerializableExtra("product",Product.class);
        setQuantityButtonAction();
        setToolbarItemAction();
        setProductData();
        setBottomMenuActions();
        String image=product.getImages();
        String[] images;
        if(image.contains("&&"))
            images=image.split("&&");
        else
            images=new String[]{image};
        ViewPagerAdapterProductDetailsPage adapter=new ViewPagerAdapterProductDetailsPage(images);
        binding.viewPagerProductDetailsPage.setAdapter(adapter);
        binding.indicator.setViewPager(binding.viewPagerProductDetailsPage);
        adapter.registerAdapterDataObserver(binding.indicator.getAdapterDataObserver());
        binding.indicator.setVisibility(View.VISIBLE);
        loadStoreIcon();
        setupReviewsRecyclerView();
    }

    private void loadStoreIcon() {
        database.getReference().child("sellers").child(product.getSellerId()).child("storeId").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                storeId=snapshot.getValue(String.class);
                if(storeId!=null && !storeId.isEmpty())
                    database.getReference().child("stores").child(storeId).child("storeLogo").addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        String logo=snapshot.getValue(String.class);
                        if (logo != null && !logo.isEmpty()) {
                            Picasso.get()
                                    .load(logo)
                                    .placeholder(R.drawable.image)
                                    .error(R.drawable.image) // fallback
                                    .into(binding.btnStore);
                        }                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    private void setBottomMenuActions() {
        binding.btnChat.setOnClickListener(e->{
            Intent intent=new Intent(this, ChatActivity.class);
            intent.putExtra("storeId",storeId);
            startActivity(intent);
        });
        binding.btnStore.setOnClickListener(e->{
            Intent intent=new Intent(this, StoreViewActivity.class);
            intent.putExtra("sellerId",product.getSellerId());
            startActivity(intent);
        });
        binding.btnAddToCart.setOnClickListener(e->{
            int quantity=Integer.parseInt(binding.tvQuantity.getText().toString());
            if(quantity==0) {
                Toast.makeText(ProductDetailsActivity.this, "Quantity must be at least 1", Toast.LENGTH_SHORT).show();
                return;
            }
            Product cartProduct=new Product(product);
            cartProduct.setQuantity(quantity);

            FirebaseFirestore.getInstance()
                    .collection("carts")
                    .document(FirebaseAuth.getInstance().getUid())
                    .collection("products")
                    .document(cartProduct.getProductId())
                    .set(cartProduct)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Added successfully", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(f -> {
                        Toast.makeText(this, "Error: " + f.getMessage(), Toast.LENGTH_LONG).show();
                    });
        });
        
        binding.btnBuyNow.setOnClickListener(e->{
            int quantity=Integer.parseInt(binding.tvQuantity.getText().toString());
            if(quantity==0) {
                Toast.makeText(ProductDetailsActivity.this, "Quantity must be at least 1", Toast.LENGTH_SHORT).show();
                return;
            }
            Product product1=new Product(product);
            product1.setQuantity(quantity);
            Intent intent=new Intent(ProductDetailsActivity.this, CheckOutActivity.class);
            intent.putExtra("product",product1);
            startActivity(intent);
        });
    }


    //set toolbar items action
    private void setToolbarItemAction() {
        binding.ivBackArrow.setOnClickListener(e->{
            finish();
        });
        
        binding.ivCart.setOnClickListener(e->{
            Toast.makeText(this, "Cart Button is Clicked", Toast.LENGTH_SHORT).show();
        });
    }


    //set Quantity related buttons action listeners
    private void setQuantityButtonAction() {
        binding.btnPlus.setOnClickListener(e->{
            int quan=Integer.parseInt(binding.tvQuantity.getText().toString());
            quan++;
            binding.tvQuantity.setText(quan+"");
        });
        
        binding.btnMinus.setOnClickListener(e->{
            int quan=Integer.parseInt(binding.tvQuantity.getText().toString());
            if(quan==0)
                return;
            quan--;
            binding.tvQuantity.setText(quan+"");
        });
    }

    //set product data to textViews and images
    private void setProductData() {
        binding.tvProductTitle.setText(product.getProductTitle());
        binding.ratingBar.setRating(product.getRating());
        binding.tvRating.setText(product.getRating()+"");
        binding.tvOriginalPrice.setText(product.getPrice()+"");
        binding.tvSalePrice.setText(product.getPrice()+"");
        binding.tvDiscount.setText("0%");
        String bulletPoints=product.getBulletPoints();
        String[] point=bulletPoints.split("&&");
        binding.tvHighlight1.setText(point[0]);
        binding.tvHighlight2.setText(point[1]);
        binding.tvHighlight3.setText(point[2]);
        binding.tvDiscription.setText(product.getProductDes());
    }

    private void setupReviewsRecyclerView() {
        reviewAdapter = new ReviewAdapter(this);
        binding.rvReviews.setLayoutManager(new LinearLayoutManager(this));
        binding.rvReviews.setAdapter(reviewAdapter);
        loadReviews();
    }

    private void loadReviews() {
        CollectionReference reference = FirebaseFirestore.getInstance()
                .collection("ProductReviews")
                .document(product.getProductId())
                .collection("reviews");

        reference.orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<ReviewModel> reviews = querySnapshot.toObjects(ReviewModel.class);
                    reviewAdapter.setReviews(reviews);

                    if (reviews.isEmpty()) {
                        binding.tvNoReviews.setVisibility(View.VISIBLE);
                        binding.rvReviews.setVisibility(View.GONE);
                    } else {
                        binding.tvNoReviews.setVisibility(View.GONE);
                        binding.rvReviews.setVisibility(View.VISIBLE);
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(
                            this,
                            "Failed to load reviews",
                            Toast.LENGTH_SHORT
                    ).show();
                });
    }


}