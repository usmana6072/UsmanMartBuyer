package com.techtitans.usman.usmanmartbuyer.recyclerViewAdapters;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.squareup.picasso.Picasso;
import com.techtitans.usman.usmanmartbuyer.CheckOutActivity;
import com.techtitans.usman.usmanmartbuyer.ProductDetailsActivity;
import com.techtitans.usman.usmanmartbuyer.R;
import com.techtitans.usman.usmanmartbuyer.interfaces.OnCallBackListener;
import com.techtitans.usman.usmanmartbuyer.models.Product;

import java.util.ArrayList;

public class ProductViewCartViewAdapter extends RecyclerView.Adapter<ProductViewCartViewAdapter.ViewHolder>{
    ArrayList<Product> list;
    Context context;
    OnCallBackListener listener;

    public ProductViewCartViewAdapter(ArrayList<Product> list, OnCallBackListener listener, Context context) {
        this.list = list;
        this.listener = listener;
        this.context = context;
    }

    public ProductViewCartViewAdapter(ArrayList<Product> list, Context context) {
        this.list = list;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view= LayoutInflater.from(context).inflate(R.layout.product_sample_cart_activity,parent,false);

        return new ViewHolder(view);
    }

    @SuppressLint("DefaultLocale")
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product=list.get(position);
        Picasso.get().load(product.getMainImage()).placeholder(R.drawable.image).into(holder.mainImage);
        holder.title.setText(product.getProductTitle());
        holder.id.setText(product.getProductId());
        holder.price.setText(String.format("%.2f",product.getPrice()*product.getQuantity()));
        holder.quantity.setText(""+product.getQuantity());

        holder.itemView.setOnClickListener(e->{
            Intent intent = new Intent(context, ProductDetailsActivity.class);
            intent.putExtra("product",product);
            context.startActivity(intent);
        });

        holder.btnMenu.setOnClickListener(v->{
            PopupMenu popupMenu = new PopupMenu(v.getContext(), v);
            popupMenu.inflate(R.menu.product_cart_view_menu);

            popupMenu.show();
            popupMenu.setOnMenuItemClickListener(item->{
                if(item.getItemId()==R.id.removeItem){
                    listener.onCallBack(product.getProductId());
                }else if(item.getItemId()==R.id.checkOutItem){
                    Intent intent = new Intent(context, CheckOutActivity.class);
                    intent.putExtra("product",product);
                    context.startActivity(intent);
                }
                return true;
            });
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder{
        ImageView mainImage,btnMenu;
        TextView title,id,price,quantity;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            mainImage=itemView.findViewById(R.id.productMainImage);
            title=itemView.findViewById(R.id.tvProductTitle);
            id=itemView.findViewById(R.id.tvProductId);
            price=itemView.findViewById(R.id.tvPrice);
            quantity=itemView.findViewById(R.id.tvProductQuantity);
            btnMenu=itemView.findViewById(R.id.ivMenu);
        }
    }
}
