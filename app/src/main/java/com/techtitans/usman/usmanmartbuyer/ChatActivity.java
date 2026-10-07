package com.techtitans.usman.usmanmartbuyer;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;
import com.techtitans.usman.usmanmartbuyer.databinding.ActivityChatBinding;
import com.techtitans.usman.usmanmartbuyer.helperclasses.Data;
import com.techtitans.usman.usmanmartbuyer.helperclasses.FcmAccessTokenManager;
import com.techtitans.usman.usmanmartbuyer.helperclasses.NotificationSender;
import com.techtitans.usman.usmanmartbuyer.interfaces.ApiService;
import com.techtitans.usman.usmanmartbuyer.models.StoreModel;
import com.techtitans.usman.usmanmartbuyer.recyclerViewAdapters.ChatDetailsAdapter;
import com.techtitans.usman.usmanmartbuyer.recyclerViewModals.MessageModel;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.ArrayList;
import java.util.Date;

import okhttp3.ResponseBody;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ChatActivity extends AppCompatActivity {

    FirebaseDatabase database=FirebaseDatabase.getInstance();
    FirebaseAuth auth=FirebaseAuth.getInstance();
    ActivityChatBinding binding;

    String receiverId;
    String senderId=auth.getUid();
    String receiverRoom;
    String senderRoom;
    ArrayList<MessageModel> messages=new ArrayList<>();
    ChatDetailsAdapter adapter;
    ApiService apiService;
    String fcmToken;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding=ActivityChatBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            int bottomPadding = Math.max(systemBars.bottom, ime.bottom);
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, bottomPadding);

            if (ime.bottom > 0 && messages.size() > 0) {
                binding.recyclerMessages.post(() -> binding.recyclerMessages.scrollToPosition(messages.size() - 1));
            }
            return insets;
        });

        binding.etMessageInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus && messages.size() > 0) {
                binding.recyclerMessages.postDelayed(() -> binding.recyclerMessages.scrollToPosition(messages.size() - 1), 200);
            }
        });
        receiverId=getIntent().getStringExtra("storeId");
        loadPageHeader();
        senderRoom=senderId+receiverId;
        receiverRoom=receiverId+senderId;
        binding.btnSendMessage.setOnClickListener(e->{
            sendMessage();
        });

        loadChat();
        adapter=new ChatDetailsAdapter(this,messages,senderId);
        binding.recyclerMessages.setAdapter(adapter);
        binding.recyclerMessages.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerMessages.scrollToPosition(messages.size()-1);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://fcm.googleapis.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService =
                retrofit.create(ApiService.class);
        getFCMToken(receiverId);
    }

    private void loadChat() {
        messages.clear();
        database.getReference().child("chats").child(senderRoom).orderByChild("messageTime").limitToLast(50).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                messages.clear();

                if (!snapshot.exists()) {
                    adapter.notifyDataSetChanged();
                    return;
                }

                for (DataSnapshot snapshot1 : snapshot.getChildren()) {
                    MessageModel model = snapshot1.getValue(MessageModel.class);

                    if (model != null) {
                        messages.add(model);
                        model.setSeen(true);
                    }
                }

                adapter.notifyDataSetChanged();

                if(messages.size() > 0){
                    binding.recyclerMessages.scrollToPosition(messages.size() - 1);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
        binding.progressBarMessages.setVisibility(View.INVISIBLE);
    }

    private void sendMessage() {
    String text = binding.etMessageInput.getText().toString();
    binding.etMessageInput.setText("");
    if (text.isEmpty())
        return;

    DatabaseReference reference = database.getReference().child("chats").child(senderRoom).push();
    MessageModel message = new MessageModel(senderId, receiverId, text, new Date().getTime(), reference.getKey());
    message.setSeen(true);
    reference.setValue(message);

    DatabaseReference reference2 = database.getReference().child("chats").child(receiverRoom).push();
    message.setSeen(false);
    reference2.setValue(message);
    adapter.notifyDataSetChanged();

    // Fetch the token live on-demand to guarantee it's available and fresh!
        database.getReference().child("stores").child(receiverId).child("sellerId")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (!snapshot.exists()) {
                            Log.w("ChatActivity", "stores/" + receiverId + "/sellerId NOT FOUND");
                            return;
                        }
                        String sellerId = snapshot.getValue(String.class);
                        Log.d("ChatActivity", "sellerId = " + sellerId);

                        database.getReference().child("sellers").child(sellerId).child("fcmToken")
                                .addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                                        if (!snapshot.exists()) {
                                            Log.w("ChatActivity", "sellers/" + sellerId + "/fcmToken NOT FOUND");
                                            return;
                                        }
                                        Log.d("ChatActivity", "seller token found, sending push");
                                        sendNotification(message, snapshot.getValue(String.class));
                                    }

                                    @Override
                                    public void onCancelled(@NonNull DatabaseError error) {
                                        Log.e("ChatActivity", "token read cancelled: " + error.getMessage());
                                    }
                                });
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e("ChatActivity", "sellerId read cancelled: " + error.getMessage());
                    }
                });}

    private void loadPageHeader() {
        database.getReference().child("stores").child(receiverId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                StoreModel model=snapshot.getValue(StoreModel.class);
                if(model!=null){
                    Picasso.get().load(model.getStoreLogo()).placeholder(R.drawable.add_user).into(binding.imgToolbarStoreLogo);
                    binding.tvToolbarStoreName.setText(model.getStoreName());
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    private void sendNotification(MessageModel model, String fcm) {
        if (fcm == null || fcm.isEmpty()) {
            Log.w("ChatActivity", "No FCM token for receiver yet, skipping push notification");
            return;
        }

        Data data = new Data(auth.getCurrentUser().getDisplayName(), model.getMessageText(),senderId,receiverId);
        NotificationSender sender = new NotificationSender(fcm, data);
        String projectId = com.google.firebase.FirebaseApp.getInstance().getOptions().getProjectId();

        FcmAccessTokenManager.getAccessToken(this, new FcmAccessTokenManager.TokenCallback() {
            @Override
            public void onToken(String accessToken) {
                apiService.sendNotification(projectId, "Bearer " + accessToken, sender)
                        .enqueue(new Callback<ResponseBody>() {
                            @Override
                            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                                if (response.isSuccessful()) {
                                    Log.d("ChatActivity", "Notification sent: " + response.code());
                                } else {
                                    try {
                                        String error = response.errorBody() != null ? response.errorBody().string() : "unknown";
                                        Log.e("ChatActivity", "FCM rejected request: " + response.code() + " " + error);
                                    } catch (Exception ignored) {}
                                }
                            }

                            @Override
                            public void onFailure(Call<ResponseBody> call, @NonNull Throwable t) {
                                Log.e("ChatActivity", "Network failure sending notification", t);
                            }
                        });
            }

            @Override
            public void onError(Exception e) {
                Log.e("ChatActivity", "Failed to get FCM access token", e);
                Toast.makeText(ChatActivity.this, "Couldn't get push token: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void getFCMToken(String id){
        database.getReference().child("stores").child(id).child("sellerId").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if(!snapshot.exists())
                    return;
                String sellerId=snapshot.getValue(String.class);
                database.getReference().child("sellers").child(sellerId).child("fcmToken").addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if(!snapshot.exists())
                            return;
                        fcmToken=snapshot.getValue(String.class);
                    }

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
}