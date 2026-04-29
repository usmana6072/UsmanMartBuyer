package com.techtitans.usman.usmanmartbuyer.fragments;

import android.app.AlertDialog;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.techtitans.usman.usmanmartbuyer.R;
import com.techtitans.usman.usmanmartbuyer.databinding.FragmentCartBinding;
import com.techtitans.usman.usmanmartbuyer.interfaces.OnCallBackListener;
import com.techtitans.usman.usmanmartbuyer.models.Product;
import com.techtitans.usman.usmanmartbuyer.recyclerViewAdapters.ProductViewCartViewAdapter;

import java.util.ArrayList;

public class CartFragment extends Fragment {

    public CartFragment() {
        // Required empty public constructor
    }
    FragmentCartBinding binding;
    ArrayList<Product> products=new ArrayList<>();
    ProductViewCartViewAdapter adapter;
    FirebaseFirestore db;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding=FragmentCartBinding.inflate(inflater, container, false);
        db=FirebaseFirestore.getInstance();
        adapter=new ProductViewCartViewAdapter(products, new OnCallBackListener() {
            @Override
            public void onCallBack(String id) {
                executeCallBack(id);
            }
        }, getContext());
        db.collection("carts").document(FirebaseAuth.getInstance().getUid()).collection("products").get().addOnSuccessListener(queryDocumentSnapshots -> {
            for (DocumentSnapshot doc : queryDocumentSnapshots) {
                Product p = doc.toObject(Product.class);
                products.add(p);
            }
            adapter.notifyDataSetChanged();
        });
        binding.recyclerViewCartFragment.setAdapter(adapter);
        LinearLayoutManager layoutManager=new LinearLayoutManager(getContext());
        binding.recyclerViewCartFragment.setLayoutManager(layoutManager);
        return binding.getRoot();
    }

    private void executeCallBack(String id) {
        AlertDialog.Builder builder= new AlertDialog.Builder(getContext()).setMessage("Are you Sure you want to remove this item")
                .setTitle("Confirmation")
                .setPositiveButton("Yes", (dialog, which) -> {
                    FirebaseFirestore.getInstance()
                            .collection("carts")
                            .document(FirebaseAuth.getInstance().getUid())
                            .collection("products")
                            .document(id)
                            .delete()
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(getContext(), "Product removed", Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            });
                    for(int i=0;i<products.size();i++){
                        if(products.get(i).getProductId().equals(id))
                            products.remove(i);
                        adapter.notifyDataSetChanged();
                    }
                })
                .setNegativeButton("No", (dialog, which) -> {
                    dialog.dismiss();
                });
        builder.show();
    }
}