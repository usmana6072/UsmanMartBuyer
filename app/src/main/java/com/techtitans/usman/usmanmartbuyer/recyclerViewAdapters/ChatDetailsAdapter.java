package com.techtitans.usman.usmanmartbuyer.recyclerViewAdapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.techtitans.usman.usmanmartbuyer.R;
import com.techtitans.usman.usmanmartbuyer.recyclerViewModals.MessageModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class ChatDetailsAdapter extends RecyclerView.Adapter<ChatDetailsAdapter.ViewHolder> {

    protected Context context;
    protected  ArrayList<MessageModel> messages;
    protected  String senderId;

    int SENDER_VIEW_TYPE=1;
    int RECEIVER_VIEW_TYPE=2;


    public ChatDetailsAdapter(Context context, ArrayList<MessageModel> messages,String senderId) {
        this.context = context;
        this.messages = messages;
        this.senderId=senderId;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        if(viewType==SENDER_VIEW_TYPE)
            view= LayoutInflater.from(context).inflate(R.layout.item_message_buyer,parent,false);
        else
            view= LayoutInflater.from(context).inflate(R.layout.item_message_seller,parent,false);
        return new ViewHolder(view);

    }

    @Override
    public int getItemViewType(int position) {
        if(messages.get(position).getUserId().equals(senderId))
            return SENDER_VIEW_TYPE;
        else
            return RECEIVER_VIEW_TYPE;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MessageModel model=messages.get(position);
        holder.messageText.setText(model.getMessageText());
        SimpleDateFormat format=new SimpleDateFormat("h:m");
        holder.messageTime.setText(format.format(new Date(model.getMessageTime())));
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder{

        TextView messageText;
        TextView messageTime;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            messageText=itemView.findViewById(R.id.tvMessageText);
            messageTime=itemView.findViewById(R.id.tvMessageTime);
        }

    }
}
