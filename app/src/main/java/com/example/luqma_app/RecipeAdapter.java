package com.example.luqma_app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {

    public interface OnRecipeClickListener {
        void onRecipeClick(Recipe recipe);
    }

    private List<Recipe> recipes;
    private final OnRecipeClickListener listener;

    public RecipeAdapter(List<Recipe> recipes, OnRecipeClickListener listener) {
        this.recipes = (recipes != null) ? recipes : new ArrayList<>();
        this.listener = listener;
    }

    public void setRecipes(List<Recipe> newRecipes) {
        this.recipes = newRecipes;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recipe, parent, false);
        return new RecipeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        Recipe recipe = recipes.get(position);

        holder.titleTv.setText(recipe.getTitle());

        String category = "sweet".equals(recipe.getCategory()) ? "Sweet" : "Savory";
        holder.infoTv.setText(recipe.getPrepTime() + " min • " + category);

        holder.budgetTv.setVisibility(recipe.isBudget() ? View.VISIBLE : View.GONE);

        Glide.with(holder.itemView.getContext())
                .load(recipe.getImageUrl())
                .placeholder(R.drawable.camera_icon)
                .error(R.drawable.camera_icon)
                .centerCrop()
                .into(holder.recipeIv);

        holder.itemView.setOnClickListener(v -> listener.onRecipeClick(recipe));
    }

    @Override
    public int getItemCount() {
        return recipes != null ? recipes.size() : 0;
    }

    static class RecipeViewHolder extends RecyclerView.ViewHolder {
        ImageView recipeIv;
        TextView titleTv, infoTv, budgetTv;

        RecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            recipeIv = itemView.findViewById(R.id.recipeIv);
            titleTv = itemView.findViewById(R.id.titleTv);
            infoTv = itemView.findViewById(R.id.infoTv);
            budgetTv = itemView.findViewById(R.id.budgetTv);
        }
    }
}
