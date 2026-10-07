package com.techtitans.usman.usmanmartbuyer;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.techtitans.usman.usmanmartbuyer.databinding.ActivityEditAddressBinding;
import com.techtitans.usman.usmanmartbuyer.models.BuyerModel;

public class EditAddressActivity extends AppCompatActivity {

    FirebaseDatabase database=FirebaseDatabase.getInstance();
    FirebaseAuth auth=FirebaseAuth.getInstance();
    ActivityEditAddressBinding binding;
    BuyerModel user;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding=ActivityEditAddressBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        binding.btnBack.setOnClickListener(e->{
            finish();
        });
        user=getIntent().getSerializableExtra("user", BuyerModel.class);
        setUserData();

        binding.btnSaveAddress.setOnClickListener(e->{
            String address,city,postalCode;
            address=binding.etAddress.getText().toString();
            city=binding.etCity.getText().toString();
            postalCode=binding.etPostalCode.getText().toString();
            if(address.isEmpty() || postalCode.isEmpty() || city.isEmpty())
                return;
            user.setAddress(address);
            user.setPostalCode(postalCode);
            user.setCity(city);
            database.getReference().child("buyers").child(auth.getUid()).setValue(user).addOnSuccessListener(new OnSuccessListener<Void>() {
                @Override
                public void onSuccess(Void unused) {
                    Toast.makeText(EditAddressActivity.this, "Address Updated Successfully", Toast.LENGTH_SHORT).show();
                }
            });
        });

    }

    private void setUserData() {
        binding.etAddress.setText(user.getAddress()+"");
        binding.etCity.setText(user.getCity()+"");
        binding.etPostalCode.setText(user.getPostalCode()+"");
    }
}