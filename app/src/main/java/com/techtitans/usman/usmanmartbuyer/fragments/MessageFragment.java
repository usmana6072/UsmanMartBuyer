package com.techtitans.usman.usmanmartbuyer.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.techtitans.usman.usmanmartbuyer.databinding.FragmentMessageBinding;
import com.techtitans.usman.usmanmartbuyer.recyclerViewAdapters.ChatItemAdapter;

import java.util.ArrayList;

public class MessageFragment extends Fragment {
    public MessageFragment() {
        // Required empty public constructor
    }

    FragmentMessageBinding binding;
    FirebaseDatabase database=FirebaseDatabase.getInstance();
    FirebaseAuth auth=FirebaseAuth.getInstance();
    String senderId=auth.getUid();
    ArrayList<String> chatStores=new ArrayList<>();
    ChatItemAdapter adapter;



    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding=FragmentMessageBinding.inflate(inflater,container, false);

        loadChatStores();
        adapter=new ChatItemAdapter(getContext(),chatStores);
        binding.recyclerConversations.setAdapter(adapter);
        binding.recyclerConversations.setLayoutManager(new LinearLayoutManager(getContext()));
        return binding.getRoot();
    }

    private void loadChatStores(){
        DatabaseReference reference=database.getReference().child("stores");
        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                chatStores.clear();
                for(DataSnapshot snapshot1:snapshot.getChildren()){
                    String receiverId=snapshot1.getKey();
                    String chatId=senderId+receiverId;
                    database.getReference().child("chats").child(chatId).addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot3) {
                            if(snapshot3.exists()) {
                                chatStores.add(receiverId);
                                adapter.notifyDataSetChanged();
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {

                        }
                    });
                }
                binding.progressBar.setVisibility(View.INVISIBLE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }
}