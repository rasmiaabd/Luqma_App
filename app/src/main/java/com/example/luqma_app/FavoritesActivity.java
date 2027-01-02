package com.example.luqma_app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class FavoritesActivity extends AppCompatActivity {

    private final List<Recipe> favoriteRecipes = new ArrayList<>();
    private RecipeAdapter adapter;
    private RecyclerView favoritesRv;
    private TextView emptyFavoritesTv;
    private FavoritesHelper favoritesHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        ImageView backIv = findViewById(R.id.backIv);
        favoritesRv = findViewById(R.id.favoritesRv);
        emptyFavoritesTv = findViewById(R.id.emptyFavoritesTv);

        backIv.setOnClickListener(v -> finish());

        favoritesHelper = new FavoritesHelper();

        adapter = new RecipeAdapter(favoriteRecipes, recipe -> {
            Intent intent = new Intent(this, RecipeDetailsActivity.class);
            intent.putExtra(RecipeDetailsActivity.EXTRA_RECIPE, recipe);
            startActivity(intent);
        });

        favoritesRv.setLayoutManager(new LinearLayoutManager(this));
        favoritesRv.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFavorites();
    }

    private void loadFavorites() {
        favoritesHelper.getFavoriteRecipes(recipes -> {
            favoriteRecipes.clear();
            if (recipes != null) {
                favoriteRecipes.addAll(recipes);
            }
            adapter.notifyDataSetChanged();

            boolean isEmpty = favoriteRecipes.isEmpty();
            emptyFavoritesTv.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            favoritesRv.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        });
    }
}

