package com.techtitans.usman.usmanmartbuyer;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firestore.v1.StructuredQuery;
import com.squareup.picasso.Picasso;
import com.techtitans.usman.usmanmartbuyer.databinding.ActivityCheckOutBinding;
import com.techtitans.usman.usmanmartbuyer.models.BuyerModel;
import com.techtitans.usman.usmanmartbuyer.models.OrderModel;
import com.techtitans.usman.usmanmartbuyer.models.Product;

import java.util.Date;

public class CheckOutActivity extends AppCompatActivity {

    FirebaseDatabase database=FirebaseDatabase.getInstance();
    FirebaseFirestore firestore=FirebaseFirestore.getInstance();
    FirebaseAuth auth=FirebaseAuth.getInstance();
    ActivityCheckOutBinding binding;
    BuyerModel buyer;
    Product product;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding=ActivityCheckOutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        product=getIntent().getSerializableExtra("product", Product.class);
        database.getReference().child("buyers").child(auth.getUid()).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                buyer=snapshot.getValue(BuyerModel.class);
                fillDetails();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

        binding.btnPlaceOrder.setOnClickListener(e->{
            if(buyer.getAddress().isEmpty() || buyer.getPhone().isEmpty()){
                Toast.makeText(this, "Please first add Address and Phone to Place order", Toast.LENGTH_SHORT).show();
                return;
            }
            OrderModel order=getOrderObject();
            String orderId=new Date().getTime()+"";
            order.setOrderId(orderId);
            database.getReference().child("products").child(product.getProductId()).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    Product product1=snapshot.getValue(Product.class);
                    if(product1.getQuantity()<order.getQuantity()){
                        Toast.makeText(CheckOutActivity.this, "Selected number of Products are not available at At time Try later", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    firestore.collection("orders").document(orderId).set(order).addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void unused) {
                            Toast.makeText(CheckOutActivity.this, "Order created Successfully", Toast.LENGTH_SHORT).show();
                            database.getReference().child("products").child(product1.getProductId()).child("quantity").setValue(product1.getQuantity()-order.getQuantity());
                            database.getReference().child("buyers").child(buyer.getBuyerId()).child("totalPurchase").setValue(buyer.getTotalPurchase()+order.getTotalPrice());
                            database.getReference().child("buyers").child(buyer.getBuyerId()).child("totalOrders").setValue(buyer.getTotalOrders()+1);
                            firestore.collection("carts").document(buyer.getBuyerId()).collection("products").document(product.getProductId()).delete();
                            finish();
                        }
                    });
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {

                }
            });
        });

    }

    private OrderModel getOrderObject() {
        OrderModel model=new OrderModel(product.getSellerId(),buyer.getBuyerId(),product.getProductId(),product.getProductTitle(),product.getMainImage(),product.getQuantity(),product.getPrice());
        model.setTotalPrice(product.getPrice()*product.getQuantity());
        model.setShippingAddress(binding.tvBuyerAddress.getText().toString());
        model.setOrderStatus("Processing");
        model.setPaymentMethod("Cash On Delivery");
        model.setCreatedAt(new Date().getTime());
        model.setBuyerName(buyer.getUserName());
        model.setBuyerPhone(buyer.getPhone());

        return model;
    }

    private void fillDetails() {
        Picasso.get().load(product.getMainImage()).placeholder(R.drawable.image).error(R.drawable.image).into(binding.imgProduct);
        binding.tvTitle.setText(product.getProductTitle());
        binding.tvQuantity.setText("Qnt: "+product.getQuantity());
        binding.tvProductId.setText(product.getProductId());
        binding.tvTotal.setText(String.format("%.2f",product.getPrice()));
        binding.tvBuyerPhone.setText(buyer.getPhone()+"");
        binding.tvBuyerAddress.setText(String.format("%s, %s, %s",buyer.getAddress(),buyer.getCity(),buyer.getPostalCode()));
        binding.tvBuyerName.setText(buyer.getUserName());
        binding.tvTotalPrice.setText(String.format("%.2f",product.getPrice()*product.getQuantity()));
        binding.tvTotalfinal.setText(String.format("%.2f",product.getPrice()*product.getQuantity()));
    }
}