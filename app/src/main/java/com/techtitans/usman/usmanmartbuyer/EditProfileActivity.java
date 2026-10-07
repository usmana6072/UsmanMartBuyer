package com.techtitans.usman.usmanmartbuyer;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import com.github.drjacky.imagepicker.ImagePicker;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.squareup.picasso.Picasso;
import com.techtitans.usman.usmanmartbuyer.databinding.ActivityEditProfileBinding;
import com.techtitans.usman.usmanmartbuyer.models.BuyerModel;

import java.net.URI;
import java.util.Map;

public class EditProfileActivity extends AppCompatActivity {

    FirebaseDatabase database;
    FirebaseAuth auth;
    ActivityEditProfileBinding binding;
    BuyerModel user;
    Uri imageuri;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding=ActivityEditProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        database=FirebaseDatabase.getInstance();
        auth=FirebaseAuth.getInstance();
        user=getIntent().getSerializableExtra("user", BuyerModel.class);
        binding.etEmail.setText(user.getEmail());
        binding.etPhone.setText(user.getPhone());
        binding.etUserName.setText(user.getUserName());
        Picasso.get().load(user.getProfilePic()).placeholder(R.drawable.image).into(binding.ivUserProfile);
        binding.btnUpdateInformation.setOnClickListener(e->{
            String name,email,phone;
            name=binding.etUserName.getText().toString();
            email=binding.etEmail.getText().toString();
            phone=binding.etPhone.getText().toString();
            if(name.isEmpty() || email.isEmpty() ||phone.isEmpty()){
                Toast.makeText(this, "No field can be empty", Toast.LENGTH_SHORT).show();
                return;
            }
            user.setUserName(name);
            user.setEmail(email);
            user.setPhone(phone);
            database.getReference().child("buyers").child(auth.getUid()).setValue(user).addOnSuccessListener(new OnSuccessListener<Void>() {
                @Override
                public void onSuccess(Void unused) {
                    Toast.makeText(EditProfileActivity.this, "Information updated Successfully", Toast.LENGTH_SHORT).show();
                }
            });
        });

        binding.imageViewEditProfile.setOnClickListener(e->{
            Intent intent=new Intent();
            intent.setAction(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            startActivityForResult(intent,22);
        });

        binding.backArrow.setOnClickListener(e->{
            finish();
        });
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 22 && resultCode == RESULT_OK && data != null) {

            imageuri = data.getData();
            if(imageuri==null)
                Toast.makeText(this, "error", Toast.LENGTH_SHORT).show();
            if (imageuri != null) {
                binding.ivUserProfile.setImageURI(imageuri);
                MediaManager.get().upload(imageuri).callback(new UploadCallback() {
                    @Override
                    public void onStart(String requestId) {

                    }

                    @Override
                    public void onProgress(String requestId, long bytes, long totalBytes) {

                    }

                    @Override
                    public void onSuccess(String requestId, Map resultData) {
                        String imageUrl = resultData.get("secure_url").toString();
                        database.getReference().child("buyers").child(auth.getUid()).child("profilePic").setValue(imageUrl).addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void unused) {
                                Toast.makeText(EditProfileActivity.this, "Image updated Successfully", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }

                    @Override
                    public void onError(String requestId, ErrorInfo error) {
                        Toast.makeText(EditProfileActivity.this, error.getDescription(), Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onReschedule(String requestId, ErrorInfo error) {

                    }
                }).dispatch();

            } else {
                Toast.makeText(this, "Image not selected", Toast.LENGTH_SHORT).show();
            }
        }
    }
}