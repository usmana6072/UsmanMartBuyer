package com.techtitans.usman.usmanmartbuyer.recyclerViewAdapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;
import com.techtitans.usman.usmanmartbuyer.ChatActivity;
import com.techtitans.usman.usmanmartbuyer.R;
import com.techtitans.usman.usmanmartbuyer.models.StoreModel;
import com.techtitans.usman.usmanmartbuyer.recyclerViewModals.MessageModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class ChatItemAdapter extends RecyclerView.Adapter<ChatItemAdapter.ViewHolder> {

    Context context;
    ArrayList<String> stores;

    public ChatItemAdapter(Context context, ArrayList<String> stores) {
        this.context = context;
        this.stores = stores;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_conversation, parent, false);
        return new ViewHolder(view);
    }

    StoreModel store;
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String receiver=stores.get(position);
        String chat= FirebaseAuth.getInstance().getUid()+receiver;
        FirebaseDatabase.getInstance().getReference().child("stores").child(receiver).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                store=snapshot.getValue(StoreModel.class);
                Picasso.get().load(store.getStoreLogo()).placeholder(R.drawable.add_user).into(holder.logo);
                holder.storeName.setText(store.getStoreName());
                FirebaseDatabase.getInstance().getReference().child("chats")
                        .child(chat).orderByChild("messageTime").limitToLast(1).addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                if(!snapshot.exists()){
                                    holder.lastMessage.setText("");
                                    holder.lastMessageTime.setText("00:00");
                                    return;
                                }
                                MessageModel model=snapshot.getValue(MessageModel.class);
                                if(model!=null){
                                    holder.lastMessage.setText(model.getMessageText());
                                    SimpleDateFormat format = new SimpleDateFormat("h:m");
                                    holder.lastMessageTime.setText(format.format(new Date(model.getMessageTime())));
                                    if(model.isSeen()){
                                        holder.tvUnreadBadge.setVisibility(View.INVISIBLE);
                                    }else{
                                        holder.tvUnreadBadge.setVisibility(View.VISIBLE);
                                    }
                                }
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
        holder.itemView.setOnClickListener(e->{
            Intent intent=new Intent(context, ChatActivity.class);
            intent.putExtra("storeId",store.getStoreId());
            context.startActivity(intent);
        });

    }

    @Override
    public int getItemCount() {
        return stores.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder{

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
        }

        ImageView logo=itemView.findViewById(R.id.imgStoreLogo);
        TextView storeName=itemView.findViewById(R.id.tvStoreName);
        TextView lastMessage=itemView.findViewById(R.id.tvLastMessage);
        TextView lastMessageTime=itemView.findViewById(R.id.tvLastMessageTime);
        TextView tvUnreadBadge=itemView.findViewById(R.id.tvUnreadBadge);
    }
}
