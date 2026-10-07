package com.techtitans.usman.usmanmartbuyer;

import android.content.Intent;
import androidx.core.graphics.Insets;
import android.graphics.Rect;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;
import com.techtitans.usman.usmanmartbuyer.databinding.ActivityStoreViewBinding;
import com.techtitans.usman.usmanmartbuyer.models.Product;
import com.techtitans.usman.usmanmartbuyer.models.StoreModel;
import com.techtitans.usman.usmanmartbuyer.recyclerViewAdapters.ProductViewHomePageAdapter;

import java.util.ArrayList;
import java.util.Locale;

/**
 * Shows a seller's storefront: banner, logo, contact details, live stats, description,
 * and a grid of every product that seller has listed. Reached from ProductDetailsActivity
 * via the "sellerId" intent extra. Lets the buyer jump straight into a chat with the seller.
 */
public class StoreViewActivity extends AppCompatActivity {

    ActivityStoreViewBinding binding;
    FirebaseDatabase database;

    String sellerId;
    String storeId;
    StoreModel storeModel;

    ArrayList<Product> products = new ArrayList<>();
    ProductViewHomePageAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityStoreViewBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        database = FirebaseDatabase.getInstance();
        sellerId = getIntent().getStringExtra("sellerId");

        setupProductsRecycler();
        setupClickListeners();

        if (sellerId == null || sellerId.isEmpty()) {
            Toast.makeText(this, "Store not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadStore();
    }

    private void setupProductsRecycler() {
        adapter = new ProductViewHomePageAdapter(products, this);
        binding.rvStoreProducts.setAdapter(adapter);
        binding.rvStoreProducts.setLayoutManager(new GridLayoutManager(this, 2));
        binding.rvStoreProducts.addItemDecoration(new GridSpacingItemDecoration(2, dpToPx(12), true));
    }

    private void setupClickListeners() {
        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnChatSeller.setOnClickListener(v -> {
            if (storeId == null || storeId.isEmpty()) {
                Toast.makeText(this, "Still loading store info, try again in a second", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(this, ChatActivity.class);
            intent.putExtra("storeId", storeId);
            startActivity(intent);
        });
    }

    private void loadStore() {
        binding.progressBar.setVisibility(View.VISIBLE);

        database.getReference().child("sellers").child(sellerId).child("storeId")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        storeId = snapshot.getValue(String.class);

                        if (storeId == null || storeId.isEmpty()) {
                            binding.progressBar.setVisibility(View.GONE);
                            Toast.makeText(StoreViewActivity.this, "This seller hasn't set up a store yet", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        loadStoreDetails(storeId);
                        loadStoreProducts(sellerId);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        binding.progressBar.setVisibility(View.GONE);
                        Toast.makeText(StoreViewActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadStoreDetails(String storeId) {
        database.getReference().child("stores").child(storeId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        binding.progressBar.setVisibility(View.GONE);
                        storeModel = snapshot.getValue(StoreModel.class);
                        if (storeModel != null) bindStoreDetails();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        binding.progressBar.setVisibility(View.GONE);
                    }
                });
    }

    private void bindStoreDetails() {
        binding.tvStoreName.setText(
                storeModel.getStoreName() != null ? storeModel.getStoreName() : "Store");

        binding.tvStoreCategory.setText(
                storeModel.getCategory() != null ? storeModel.getCategory() : "General Store");

        binding.tvStoreRating.setText(String.format(Locale.getDefault(), "%.1f", storeModel.getRating()));

        binding.tvStoreAddress.setText(
                (storeModel.getAddress() != null && !storeModel.getAddress().isEmpty())
                        ? storeModel.getAddress() : "Address not provided");

        binding.tvStorePhone.setText(
                (storeModel.getPhone() != null && !storeModel.getPhone().isEmpty())
                        ? storeModel.getPhone() : "Phone not provided");

        String description = storeModel.getDescription();
        binding.tvStoreDescription.setText(
                (description == null || description.trim().isEmpty())
                        ? "This seller hasn't added a store description yet."
                        : description);

        binding.tvStatOrders.setText(String.valueOf(storeModel.getTotalOrders()));
        binding.ivVerifiedBadge.setVisibility(storeModel.isApproved() ? View.VISIBLE : View.GONE);

        Picasso.get()
                .load(storeModel.getStoreBanner())
                .placeholder(R.drawable.image)
                .error(R.drawable.image)
                .into(binding.ivBanner);

        Picasso.get()
                .load(storeModel.getStoreLogo())
                .placeholder(R.drawable.image)
                .error(R.drawable.image)
                .into(binding.ivStoreLogo);
    }

    private void loadStoreProducts(String sellerId) {
        database.getReference().child("products")
                .orderByChild("sellerId").equalTo(sellerId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        products.clear();

                        for (DataSnapshot child : snapshot.getChildren()) {
                            Product product = child.getValue(Product.class);
                            if (product != null) products.add(product);
                        }

                        adapter.notifyDataSetChanged();
                        binding.tvStatProducts.setText(String.valueOf(products.size()));

                        binding.layoutEmptyProducts.setVisibility(products.isEmpty() ? View.VISIBLE : View.GONE);
                        binding.rvStoreProducts.setVisibility(products.isEmpty() ? View.GONE : View.VISIBLE);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        // Leave the products section as-is on failure.
                    }
                });
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    /** Even spacing for a 2-column product grid (same approach as HomeFragment's grid). */
    static class GridSpacingItemDecoration extends RecyclerView.ItemDecoration {
        private final int spanCount;
        private final int spacing;
        private final boolean includeEdge;

        GridSpacingItemDecoration(int spanCount, int spacing, boolean includeEdge) {
            this.spanCount = spanCount;
            this.spacing = spacing;
            this.includeEdge = includeEdge;
        }

        @Override
        public void getItemOffsets(@NonNull Rect outRect, @NonNull View view,
                                   @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
            int position = parent.getChildAdapterPosition(view);
            int column = position % spanCount;

            if (includeEdge) {
                outRect.left = spacing - column * spacing / spanCount;
                outRect.right = (column + 1) * spacing / spanCount;
                if (position < spanCount) outRect.top = spacing;
                outRect.bottom = spacing;
            } else {
                outRect.left = column * spacing / spanCount;
                outRect.right = spacing - (column + 1) * spacing / spanCount;
                if (position >= spanCount) outRect.top = spacing;
            }
        }
    }
}
