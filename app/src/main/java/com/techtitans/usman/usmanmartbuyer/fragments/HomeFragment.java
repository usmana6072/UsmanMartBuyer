package com.techtitans.usman.usmanmartbuyer.fragments;

import android.graphics.Rect;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.techtitans.usman.usmanmartbuyer.R;
import com.techtitans.usman.usmanmartbuyer.databinding.FragmentHomeBinding;
import com.techtitans.usman.usmanmartbuyer.models.Product;
import com.techtitans.usman.usmanmartbuyer.recyclerViewAdapters.CategoryViewHomePageAdapter;
import com.techtitans.usman.usmanmartbuyer.recyclerViewAdapters.ProductViewHomePageAdapter;
import com.techtitans.usman.usmanmartbuyer.recyclerViewModals.CategoryModel;

import java.util.ArrayList;
import java.util.Locale;

public class HomeFragment extends Fragment {


    public HomeFragment() {
        // Required empty public constructor
    }
    FirebaseDatabase database;
    FirebaseAuth auth;
    ProductViewHomePageAdapter adapter;
    ArrayList<Product> products=new ArrayList<>();
    FragmentHomeBinding binding;

    int startProduct=1;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding=FragmentHomeBinding.inflate(inflater, container, false);
        database=FirebaseDatabase.getInstance();
        auth=FirebaseAuth.getInstance();

        //this is to set all categories in category view
        setCategoryAdapter();

        adapter=new ProductViewHomePageAdapter(products,getContext());
        binding.productRecycler.setAdapter(adapter);
        binding.productRecycler.setLayoutManager(new GridLayoutManager(getContext(),2));
        int spacingInPixels = 15;
        binding.productRecycler.addItemDecoration(
                new GridSpacingItemDecoration(2, spacingInPixels, true));


        //this is to load products form the database
        loadProducts();

        return binding.getRoot();
    }

    private void loadProducts() {
        Query query=database.getReference().child("products")
                .orderByChild("price")
                .startAfter(startProduct)
                .limitToFirst(10);
        query.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if(snapshot.exists()){
                    products.clear();
                    for(DataSnapshot snapshot1:snapshot.getChildren()){
                        Product product=snapshot1.getValue(Product.class);
                        if(product!=null)
                            products.add(product);
                    }
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    private void setCategoryAdapter() {
        ArrayList<CategoryModel> list=new ArrayList<>();
        CategoryViewHomePageAdapter categoryAdapter =
                new CategoryViewHomePageAdapter(list, category -> {

                    database.getReference()
                            .child("products")
                            .orderByChild("category")
                            .equalTo(category)
                            .limitToFirst(30)
                            .addListenerForSingleValueEvent(new ValueEventListener() {

                                @Override
                                public void onDataChange(@NonNull DataSnapshot snapshot) {

                                    products.clear();

                                    for (DataSnapshot data : snapshot.getChildren()) {
                                        Product product = data.getValue(Product.class);
                                        if (product != null)
                                            products.add(product);
                                    }

                                    adapter.notifyDataSetChanged();
                                }

                                @Override
                                public void onCancelled(@NonNull DatabaseError error) { }
                            });

                }, getContext());
        list.add(new CategoryModel("Electronics",getString(R.string.ElectronicsImageLink)));
        list.add(new CategoryModel("Clothing",getString(R.string.ClothingImageLink)));
        list.add(new CategoryModel("Home and Kitchen",getString(R.string.HomeAndKitchen)));
        list.add(new CategoryModel("Beauty & Personal Care",getString(R.string.BeautyAndPersonalCareImageLink)));
        list.add(new CategoryModel("Sports & Outdoors",getString(R.string.SportsImageLink)));
        list.add(new CategoryModel("Books",getString(R.string.BooksImageLink)));
        list.add(new CategoryModel("Toys & Games",getString(R.string.ToysImageLink)));
        list.add(new CategoryModel("Health & Wellness",getString(R.string.HealthImageLink)));
        list.add(new CategoryModel("Automotive",getString(R.string.AutomotiveImageLink)));
        list.add(new CategoryModel("Groceries",getString(R.string.GroceriesImageLink)));

        binding.categoryRecycler.setAdapter(categoryAdapter);
        LinearLayoutManager layoutManager=new LinearLayoutManager(getContext(),LinearLayoutManager.HORIZONTAL,false);
        binding.categoryRecycler.setLayoutManager(layoutManager);
    }

    class GridSpacingItemDecoration extends RecyclerView.ItemDecoration {

        private int spanCount;    // number of columns
        private int spacing;      // space in pixels
        private boolean includeEdge; // whether to include edges

        public GridSpacingItemDecoration(int spanCount, int spacing, boolean includeEdge) {
            this.spanCount = spanCount;
            this.spacing = spacing;
            this.includeEdge = includeEdge;
        }

        @Override
        public void getItemOffsets(Rect outRect, View view,
                                   RecyclerView parent, RecyclerView.State state) {

            int position = parent.getChildAdapterPosition(view); // item position
            int column = position % spanCount; // item column

            if (includeEdge) {
                outRect.left = spacing - column * spacing / spanCount; // spacing left
                outRect.right = (column + 1) * spacing / spanCount;    // spacing right

                if (position < spanCount) { // top edge
                    outRect.top = spacing;
                }
                outRect.bottom = spacing; // item bottom
            } else {
                outRect.left = column * spacing / spanCount; // column * ((1f / spanCount) * spacing)
                outRect.right = spacing - (column + 1) * spacing / spanCount;
                if (position >= spanCount) {
                    outRect.top = spacing; // item top
                }
            }
        }
    }
}