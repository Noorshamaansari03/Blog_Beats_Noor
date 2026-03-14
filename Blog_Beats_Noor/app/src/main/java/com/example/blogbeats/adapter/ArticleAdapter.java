package com.example.blogbeats.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.blogbeats.Model.BlogItemModel;
import com.example.blogbeats.R;
import com.example.blogbeats.databinding.ArticleItemBinding;

import java.util.ArrayList;
import java.util.List;

public class ArticleAdapter extends RecyclerView.Adapter<ArticleAdapter.BlogViewHolder> {

    private final Context context;
    private List<BlogItemModel> blogList;
    private final OnItemClickListener onItemClickListener;

    // Constructor to initialize context, list, and listener
    public ArticleAdapter(Context context, List<BlogItemModel> blogList, OnItemClickListener onItemClickListener) {
        this.context = context;
        this.blogList = blogList;
        this.onItemClickListener = onItemClickListener;
    }

    // Interface for handling item click events
    public interface OnItemClickListener {
        void onEditClick(BlogItemModel blogItem);
        void onReadMore(BlogItemModel blogItem);
        void onDeleteClick(BlogItemModel blogItem);
    }

    @NonNull
    @Override
    public BlogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ArticleItemBinding binding = ArticleItemBinding.inflate(LayoutInflater.from(context), parent, false);
        return new BlogViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull BlogViewHolder holder, int position) {
        BlogItemModel blogItem = blogList.get(position);
        holder.bind(blogItem);

        // Handling clicks
        holder.binding.readMoreBtn.setOnClickListener(v -> onItemClickListener.onReadMore(blogItem));
        holder.binding.editBtn.setOnClickListener(v -> onItemClickListener.onEditClick(blogItem));
        holder.binding.delBtn.setOnClickListener(v -> onItemClickListener.onDeleteClick(blogItem));
    }

    @Override
    public int getItemCount() {
        return blogList.size();
    }

    // Method to update the list and refresh the adapter
    public void setData(ArrayList<BlogItemModel> blogSavedList) {
        this.blogList = blogSavedList;
        notifyDataSetChanged();
    }

    public class BlogViewHolder extends RecyclerView.ViewHolder {
        private final ArticleItemBinding binding;

        public BlogViewHolder(ArticleItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        // Bind the data to the view
        public void bind(BlogItemModel blogItem) {
            binding.heading.setText(blogItem.getHeading());
            binding.userName.setText(blogItem.getUserName());
            binding.date.setText(blogItem.getDate());
            binding.post.setText(blogItem.getPost());

            String profileImageUrl = blogItem.getProfileImage();
            if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
                Glide.with(binding.profile.getContext())
                        .load(profileImageUrl)
                        .into(binding.profile);
            } else {
                Glide.with(binding.profile.getContext())
                        .load(R.drawable.bluefillbuttonshape) // Default image
                        .into(binding.profile);
            }
        }
    }
}
