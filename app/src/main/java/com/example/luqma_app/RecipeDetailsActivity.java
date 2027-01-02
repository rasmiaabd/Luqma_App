package com.example.luqma_app;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class RecipeDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_RECIPE = "recipe";

    private Recipe recipe;
    private MaterialButton deleteBt;
    private ImageButton favoriteIb;
    private FavoritesHelper favoritesHelper;
    private boolean isFavorite = false;
    private boolean firstLoad = true;

    private ImageView recipeIv;
    private TextView titleTv, infoTv, budgetTv, dateTv, descriptionTv, ingredientsTv, stepsTv;
    private LinearLayout ownerActionsLayout;
    private MaterialButton youtubeBt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_details);

        recipe = (Recipe) getIntent().getSerializableExtra(EXTRA_RECIPE);
        if (recipe == null) {
            Toast.makeText(this, "Recipe not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        favoritesHelper = new FavoritesHelper();

        recipeIv = findViewById(R.id.recipeIv);
        ImageView backIv = findViewById(R.id.backIv);
        favoriteIb = findViewById(R.id.favoriteIb);
        titleTv = findViewById(R.id.titleTv);
        infoTv = findViewById(R.id.infoTv);
        budgetTv = findViewById(R.id.budgetTv);
        dateTv = findViewById(R.id.dateTv);
        descriptionTv = findViewById(R.id.descriptionTv);
        ingredientsTv = findViewById(R.id.ingredientsTv);
        stepsTv = findViewById(R.id.stepsTv);
        ownerActionsLayout = findViewById(R.id.ownerActionsLayout);
        MaterialButton editBt = findViewById(R.id.editBt);
        deleteBt = findViewById(R.id.deleteBt);
        youtubeBt = findViewById(R.id.youtubeBt);

        showRecipe();

        setupFavoriteButton();

        editBt.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddRecipeActivity.class);
            intent.putExtra(AddRecipeActivity.EXTRA_RECIPE_ID, recipe.getId());
            intent.putExtra(AddRecipeActivity.EXTRA_RECIPE, recipe);
            startActivity(intent);
        });

        deleteBt.setOnClickListener(v -> showDeleteConfirmationDialog());

        backIv.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (firstLoad) {
            firstLoad = false;
            return;
        }
        reloadRecipe();
    }

    private void reloadRecipe() {
        String recipeId = recipe.getId();
        if (recipeId == null || recipeId.trim().isEmpty()) return;

        FirebaseFirestore.getInstance()
                .collection("recipes")
                .document(recipeId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) {
                        finish();
                        return;
                    }
                    Recipe updated = doc.toObject(Recipe.class);
                    if (updated != null) {
                        if (updated.getId() == null || updated.getId().isEmpty()) {
                            updated.setId(doc.getId());
                        }
                        recipe = updated;
                        showRecipe();
                    }
                });
    }

    private void showRecipe() {
        Glide.with(this)
                .load(recipe.getImageUrl())
                .placeholder(R.drawable.camera_icon)
                .error(R.drawable.camera_icon)
                .centerCrop()
                .into(recipeIv);

        titleTv.setText(recipe.getTitle());
        String category = "sweet".equals(recipe.getCategory()) ? "Sweet" : "Savory";
        infoTv.setText(recipe.getPrepTime() + " min • " + category);
        budgetTv.setVisibility(recipe.isBudget() ? View.VISIBLE : View.GONE);

        SimpleDateFormat format = new SimpleDateFormat("d MMM yyyy", Locale.ENGLISH);
        if (recipe.getUpdatedAt() > recipe.getCreatedAt()) {
            dateTv.setText("Last edited: " + format.format(new Date(recipe.getUpdatedAt())));
        } else {
            dateTv.setText("Added: " + format.format(new Date(recipe.getCreatedAt())));
        }

        String description = recipe.getDescription();
        if (description == null || description.isEmpty()) {
            descriptionTv.setVisibility(View.GONE);
        } else {
            descriptionTv.setVisibility(View.VISIBLE);
            descriptionTv.setText(description);
        }

        ingredientsTv.setText(makeList(recipe.getIngredients(), false));
        stepsTv.setText(makeList(recipe.getSteps(), true));

        String video = recipe.getVideoUrl();
        if (video != null && !video.isEmpty()) {
            youtubeBt.setVisibility(View.VISIBLE);
            youtubeBt.setOnClickListener(v ->
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(video))));
        } else {
            youtubeBt.setVisibility(View.GONE);
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        boolean isOwner = user != null && user.getUid().equals(recipe.getUserId());
        ownerActionsLayout.setVisibility(isOwner ? View.VISIBLE : View.GONE);
    }

    private void setupFavoriteButton() {
        String recipeId = recipe.getId();
        updateFavoriteIcon();

        if (recipeId == null || recipeId.trim().isEmpty()) {
            favoriteIb.setEnabled(false);
            return;
        }

        favoritesHelper.isFavorite(recipeId, isFav -> {
            isFavorite = isFav;
            updateFavoriteIcon();
        });

        favoriteIb.setOnClickListener(v -> {
            FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
            if (currentUser == null) {
                Toast.makeText(this, "Please sign in to save favorites", Toast.LENGTH_SHORT).show();
                return;
            }

            if (isFavorite) {
                favoritesHelper.removeFavorite(recipeId);
                isFavorite = false;
                updateFavoriteIcon();
                Toast.makeText(this, "Removed from favorites", Toast.LENGTH_SHORT).show();
            } else {
                favoritesHelper.addFavorite(recipeId);
                isFavorite = true;
                updateFavoriteIcon();
                Toast.makeText(this, "Added to favorites", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateFavoriteIcon() {
        favoriteIb.setImageResource(isFavorite ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
    }

    private void showDeleteConfirmationDialog() {
        String recipeId = recipe.getId();
        if (recipeId == null || recipeId.trim().isEmpty()) {
            Toast.makeText(this, "Cannot delete recipe: missing ID", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Delete Recipe")
                .setMessage("Are you sure you want to delete this recipe?")
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Delete", (dialog, which) -> deleteRecipeFromFirestore(recipeId))
                .show();
    }

    private void deleteRecipeFromFirestore(String recipeId) {
        deleteBt.setEnabled(false);

        FirebaseFirestore.getInstance()
                .collection("recipes")
                .document(recipeId)
                .delete()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Recipe deleted", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                })
                .addOnFailureListener(e -> {
                    deleteBt.setEnabled(true);
                    String errorMsg = e.getMessage() != null ? e.getMessage() : "Failed to delete recipe";
                    Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show();
                });
    }

    private String makeList(String text, boolean numbered) {
        if (text == null) return "";
        StringBuilder result = new StringBuilder();
        int number = 1;
        for (String line : text.split("\n")) {
            line = line.trim();
            if (line.isEmpty()) continue;
            if (result.length() > 0) result.append("\n");
            result.append(numbered ? (number++ + ". ") : "• ").append(line);
        }
        return result.toString();
    }
}