package com.techtitans.usman.usmanmartbuyer;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentTransaction;

import com.cloudinary.Cloudinary;
import com.cloudinary.android.MediaManager;
import com.cloudinary.utils.ObjectUtils;
import com.techtitans.usman.usmanmartbuyer.databinding.ActivityMainBinding;
import com.techtitans.usman.usmanmartbuyer.fragments.AboutFragment;
import com.techtitans.usman.usmanmartbuyer.fragments.CartFragment;
import com.techtitans.usman.usmanmartbuyer.fragments.HomeFragment;
import com.techtitans.usman.usmanmartbuyer.fragments.MessageFragment;

import java.util.Map;

public class MainActivity extends AppCompatActivity {

    ActivityMainBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding=ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });
        mediaManager();

        //notification permission
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){

            if(ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED){

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{
                                Manifest.permission.POST_NOTIFICATIONS
                        },
                        101);
            }
        }
        binding.bottomNavigation.setOnItemSelectedListener(item->{
            FragmentTransaction transaction=getSupportFragmentManager().beginTransaction();
            if(item.getItemId()==R.id.homeItem){
                transaction.replace(R.id.mainFragment,new HomeFragment());
            } else if(item.getItemId()==R.id.messageItem){
                transaction.replace(R.id.mainFragment,new MessageFragment());
            } else if(item.getItemId()==R.id.cartItem){
                transaction.replace(R.id.mainFragment,new CartFragment());
            }
            else if(item.getItemId()==R.id.aboutItem){
                transaction.replace(R.id.mainFragment,new AboutFragment());
            }
            transaction.commit();
            return true;
        });
    }

    private void mediaManager() {
        Map config = ObjectUtils.asMap(
                "cloud_name", "dyfjjuzkv",
                "api_key", "435459636372791",
                "api_secret", "P-SNm_VeMHo7XhYe-YH5gEx8BSw",
                "secure", true
        );

        try {
            MediaManager.init(this, config);
        } catch (IllegalStateException ignored) {
            // already initialized
        }
    }
}