package com.techtitans.usman.usmanmartbuyer.recyclerViewAdapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.squareup.picasso.Picasso;
import com.techtitans.usman.usmanmartbuyer.ChatActivity;
import com.techtitans.usman.usmanmartbuyer.ProductDetailsActivity;
import com.techtitans.usman.usmanmartbuyer.R;
import com.techtitans.usman.usmanmartbuyer.StoreViewActivity;
import com.techtitans.usman.usmanmartbuyer.models.Product;

import java.util.ArrayList;

public class ProductViewHomePageAdapter extends RecyclerView.Adapter<ProductViewHomePageAdapter.ViewHolder>{

    ArrayList<Product> list;
    Context context;

    public ProductViewHomePageAdapter(ArrayList<Product> list, Context context) {
        this.list = list;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view= LayoutInflater.from(context).inflate(R.layout.sample_product_view_homepage,null);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product=list.get(position);
        Picasso.get().load(product.getMainImage()).placeholder(R.drawable.image).into(holder.productImage);
        holder.productTitle.setText(product.getProductTitle());
        holder.productPrice.setText(product.getPrice()+" PKR");
        holder.ratingBar.setRating(product.getRating());

        holder.itemView.setOnClickListener(e->{
            Intent intent=new Intent(context, ProductDetailsActivity.class);
            intent.putExtra("product",product);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder{

        ImageView productImage;
        TextView productTitle,productPrice;
        RatingBar ratingBar;


        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            productImage=itemView.findViewById(R.id.productImage);
            productTitle=itemView.findViewById(R.id.productName);
            productPrice=itemView.findViewById(R.id.productPrice);
            ratingBar=itemView.findViewById(R.id.productRating);
        }
    }
}
