package com.techtitans.usman.usmanmartbuyer;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.messaging.FirebaseMessaging;
import com.techtitans.usman.usmanmartbuyer.databinding.ActivitySignUpActvityBinding;
import com.techtitans.usman.usmanmartbuyer.models.BuyerModel;

public class SignUpActvity extends AppCompatActivity {

    ActivitySignUpActvityBinding binding;
    FirebaseDatabase database ;
    FirebaseAuth auth;

    GoogleSignInOptions gso;
    GoogleSignInClient mGoogleSignInClient;
    public static final int RC_SIGN_IN=56;
    ProgressDialog dialog;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding=ActivitySignUpActvityBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        auth=FirebaseAuth.getInstance();
        database=FirebaseDatabase.getInstance();


        gso=new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        mGoogleSignInClient= GoogleSignIn.getClient(this,gso);

        dialog=new ProgressDialog(this);
        dialog.setTitle("Creating Your Account");
        dialog.setMessage("please wait");

        binding.btnSignUP.setOnClickListener(e->{
            dialog.show();
            String email,password,username,id;
            email=binding.etEmail.getText().toString();
            password=binding.etPassword.getText().toString();
            username=binding.etUserName.getText().toString();
            if(!email.isEmpty() && !password.isEmpty() && !username.isEmpty())
                auth.createUserWithEmailAndPassword(email,password).addOnSuccessListener(new OnSuccessListener<AuthResult>() {
                    @Override
                    public void onSuccess(AuthResult authResult) {
                        FirebaseUser user=authResult.getUser();
                        BuyerModel model=new BuyerModel(user.getUid(),username,email,password);
                        database.getReference().child("buyers").child(user.getUid()).setValue(model).addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void unused) {
                                dialog.dismiss();
                                Toast.makeText(SignUpActvity.this, "SignUp Successfully", Toast.LENGTH_SHORT).show();
                                Intent intent=new Intent(SignUpActvity.this, MainActivity.class);
                                startActivity(intent);
                                FirebaseMessaging.getInstance().getToken().addOnCompleteListener(new OnCompleteListener<String>() {
                                    @Override
                                    public void onComplete(@NonNull Task<String> task) {
                                        if(!task.isSuccessful())
                                            return;
                                        storeToken(task.getResult());
                                    }
                                });
                                finish();
                            }
                        });
                    }
                });
        });

        binding.btnGoogle.setOnClickListener(e->{
            Intent signinIntent=mGoogleSignInClient.getSignInIntent();
            startActivityForResult(signinIntent,RC_SIGN_IN);
        });

        binding.tvSignIn.setOnClickListener(e->{
            startActivity(new Intent(SignUpActvity.this, SignInActivity.class));
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if(requestCode==RC_SIGN_IN){
            Task<GoogleSignInAccount> task=GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account=task.getResult(ApiException.class);
                firebaseAuthWithGoogle(account.getIdToken());
            } catch (ApiException e) {
                Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void firebaseAuthWithGoogle(String token) {
        dialog.show();

        AuthCredential credential = GoogleAuthProvider.getCredential(token, null);

        auth.signInWithCredential(credential)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        FirebaseUser user = auth.getCurrentUser();

                        if (user == null) {
                            dialog.dismiss();
                            Toast.makeText(this, "Authentication Failed", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        checkUserExist();

                    } else {
                        dialog.dismiss();
                        Toast.makeText(this,
                                "Google Sign-In Failed: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void checkUserExist() {
        FirebaseUser user=auth.getCurrentUser();
        database.getReference()
                .child("buyers")
                .child(user.getUid())
                .get()
                .addOnSuccessListener(snapshot -> {

                    if (!snapshot.exists()) {
                        BuyerModel model = new BuyerModel();
                        model.setBuyerId(user.getUid());
                        model.setEmail(user.getEmail());
                        model.setUserName(user.getDisplayName());

                        database.getReference()
                                .child("buyers")
                                .child(user.getUid())
                                .setValue(model);
                        Intent intent = new Intent(SignUpActvity.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    }else{
                        dialog.dismiss();
                        Intent intent = new Intent(SignUpActvity.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    }

                    FirebaseMessaging.getInstance().getToken().addOnCompleteListener(new OnCompleteListener<String>() {
                        @Override
                        public void onComplete(@NonNull Task<String> task) {
                            if(!task.isSuccessful())
                                return;
                            storeToken(task.getResult());
                        }
                    });
                });
    }

    @SuppressLint("GestureBackNavigation")
    @Override
    public void onBackPressed() {
        finish();
        super.onBackPressed();
    }

    private void storeToken(String result) {
        database.getReference().child("buyers").child(auth.getUid()).child("fcmToken").setValue(result);
    }
}