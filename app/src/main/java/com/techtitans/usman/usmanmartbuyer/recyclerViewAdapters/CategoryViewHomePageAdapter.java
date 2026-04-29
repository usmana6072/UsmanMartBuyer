package com.techtitans.usman.usmanmartbuyer.recyclerViewAdapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.Firebase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;
import com.techtitans.usman.usmanmartbuyer.R;
import com.techtitans.usman.usmanmartbuyer.interfaces.OnCategoryClickListener;
import com.techtitans.usman.usmanmartbuyer.models.Product;
import com.techtitans.usman.usmanmartbuyer.recyclerViewModals.CategoryModel;

import java.util.ArrayList;

public class CategoryViewHomePageAdapter extends RecyclerView.Adapter<CategoryViewHomePageAdapter.ViewHolder> {

    ArrayList<CategoryModel> list;
    OnCategoryClickListener listener;
    Context context;

    public CategoryViewHomePageAdapter(ArrayList<CategoryModel> list,
                                       OnCategoryClickListener listener,
                                       Context context) {
        this.list = list;
        this.listener = listener;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view= LayoutInflater.from(context).inflate(R.layout.sample_category_view_homepage,null);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CategoryModel model=list.get(position);
        Picasso.get().load(model.getImage()).placeholder(R.drawable.image).into(holder.image);
        holder.category.setText(model.getName().split(" ")[0]);
        holder.itemView.setOnClickListener(v -> {
            listener.onCategoryClick(model.getName());
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder{
        ImageView image;
        TextView category;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            image= itemView.findViewById(R.id.categoryImage);
            category=itemView.findViewById(R.id.categoryName);
        }
    }
}
