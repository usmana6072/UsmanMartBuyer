package com.techtitans.usman.usmanmartbuyer.fragments;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.squareup.picasso.Picasso;
import com.techtitans.usman.usmanmartbuyer.EditAddressActivity;
import com.techtitans.usman.usmanmartbuyer.EditProfileActivity;
import com.techtitans.usman.usmanmartbuyer.OrderDetailsActivity;
import com.techtitans.usman.usmanmartbuyer.R;
import com.techtitans.usman.usmanmartbuyer.databinding.FragmentAboutBinding;
import com.techtitans.usman.usmanmartbuyer.models.BuyerModel;

public class AboutFragment extends Fragment {
    public AboutFragment() {
        // Required empty public constructor
    }

    FragmentAboutBinding binding;
    FirebaseDatabase database;
    FirebaseFirestore firestore;
    FirebaseAuth auth;
    BuyerModel user;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding=FragmentAboutBinding.inflate(inflater,container,false);
        database=FirebaseDatabase.getInstance();
        firestore=FirebaseFirestore.getInstance();
        auth=FirebaseAuth.getInstance();
        addActionListeners();
        addUserDetails();
        binding.totalOrdersView.setOnClickListener(e->{
            Intent intent=new Intent(getContext(), OrderDetailsActivity.class);
            getContext().startActivity(intent);
        });
        return binding.getRoot();
    }

    private void setOrderDetails() {
        firestore.collection("orders")
                .whereEqualTo("buyerId", user.getBuyerId())
                .whereEqualTo("orderStatus", "Processing")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    binding.tvUserTotalProcessingOrders.setText(String.valueOf(queryDocumentSnapshots.size()));
                });
        firestore.collection("orders")
                .whereEqualTo("buyerId", user.getBuyerId())
                .whereEqualTo("orderStatus", "Shipped")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    binding.tvuserTotalDeviveringOrder.setText(String.valueOf(queryDocumentSnapshots.size()));
                });
        firestore.collection("orders")
                .whereEqualTo("buyerId", user.getBuyerId())
                .whereEqualTo("orderStatus", "Completed")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    binding.tvTotalDeliveredOrders.setText(String.valueOf(queryDocumentSnapshots.size()));
                });
    }

    private void addActionListeners() {
        binding.btnEditProfile.setOnClickListener(e->{
            Intent intent=new Intent(getContext(), EditProfileActivity.class);
            intent.putExtra("user",user);
            getContext().startActivity(intent);
        });

        binding.btnAddress.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(user==null)
                    return;
                Intent intent=new Intent(getContext(), EditAddressActivity.class);
                intent.putExtra("user",user);
                getContext().startActivity(intent);
            }
        });

        binding.btnLogout.setOnClickListener(e->{
            auth.signOut();
        });
    }

    public void addUserDetails(){
        String id=auth.getUid();
        if(id!=null)
            database.getReference().child("buyers").child(id).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                user=snapshot.getValue(BuyerModel.class);
                if(user!=null) {
                    binding.tvUserEmail.setText(user.getEmail());
                    binding.tvUserName.setText(user.getUserName());
                    String phone=user.getPhone();
                    if(phone==null)
                        binding.tvUserPhone.setText("Phone not set yet");
                    else
                        binding.tvUserPhone.setText(phone+"");
                    Picasso.get().load(user.getProfilePic()).placeholder(R.drawable.image).into(binding.userProfileImage);
                    binding.tvUserTotalSpend.setText(String.format("%.2f", user.getTotalPurchase()));
                    binding.tvUserTotalOrder.setText(user.getTotalOrders()+"");
                    setOrderDetails();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }
}