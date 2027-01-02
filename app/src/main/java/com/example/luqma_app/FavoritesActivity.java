package com.example.luqma_app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class FavoritesActivity extends AppCompatActivity {

    private final List<Recipe> favoriteRecipes = new ArrayList<>();
    private RecipeAdapter adapter;
    private RecyclerView favoritesRv;
    private LinearLayout emptyLayout;
    private ProgressBar loadingPb;
    private FavoritesHelper favoritesHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        ImageView backIv = findViewById(R.id.backIv);
        favoritesRv = findViewById(R.id.favoritesRv);
        emptyLayout = findViewById(R.id.emptyLayout);
        loadingPb = findViewById(R.id.loadingPb);
        MaterialButton exploreBt = findViewById(R.id.exploreBt);

        backIv.setOnClickListener(v -> finish());

        // Go back to the Home screen to find recipes
        exploreBt.setOnClickListener(v -> {
            Intent intent = new Intent(FavoritesActivity.this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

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
        // Show the loading circle only when the list is empty
        if (favoriteRecipes.isEmpty()) {
            emptyLayout.setVisibility(View.GONE);
            loadingPb.setVisibility(View.VISIBLE);
        }

        favoritesHelper.getFavoriteRecipes(recipes -> {
            loadingPb.setVisibility(View.GONE);

            favoriteRecipes.clear();
            if (recipes != null) {
                favoriteRecipes.addAll(recipes);
            }
            adapter.notifyDataSetChanged();

            boolean isEmpty = favoriteRecipes.isEmpty();
            emptyLayout.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            favoritesRv.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        });
    }
}

