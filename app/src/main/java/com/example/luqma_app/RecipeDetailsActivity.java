package com.example.luqma_app;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class RecipeDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_RECIPE = "recipe";

    private Recipe recipe;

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

        ImageView recipeIv = findViewById(R.id.recipeIv);
        ImageView backIv = findViewById(R.id.backIv);
        TextView titleTv = findViewById(R.id.titleTv);
        TextView infoTv = findViewById(R.id.infoTv);
        TextView budgetTv = findViewById(R.id.budgetTv);
        TextView dateTv = findViewById(R.id.dateTv);
        TextView descriptionTv = findViewById(R.id.descriptionTv);
        TextView ingredientsTv = findViewById(R.id.ingredientsTv);
        TextView stepsTv = findViewById(R.id.stepsTv);
        LinearLayout ownerActionsLayout = findViewById(R.id.ownerActionsLayout);
        MaterialButton editBt = findViewById(R.id.editBt);
        MaterialButton deleteBt = findViewById(R.id.deleteBt);
        MaterialButton youtubeBt = findViewById(R.id.youtubeBt);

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
            descriptionTv.setText(description);
        }

        ingredientsTv.setText(makeList(recipe.getIngredients(), false));
        stepsTv.setText(makeList(recipe.getSteps(), true));

        String video = recipe.getVideoUrl();
        if (video != null && !video.isEmpty()) {
            youtubeBt.setVisibility(View.VISIBLE);
            youtubeBt.setOnClickListener(v ->
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(video))));
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        boolean isOwner = user != null && user.getUid().equals(recipe.getUserId());
        ownerActionsLayout.setVisibility(isOwner ? View.VISIBLE : View.GONE);

        editBt.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddRecipeActivity.class);
            intent.putExtra(AddRecipeActivity.EXTRA_RECIPE_ID, recipe.getId());
            intent.putExtra(AddRecipeActivity.EXTRA_RECIPE, recipe);
            startActivity(intent);
        });

        deleteBt.setOnClickListener(v ->
                Toast.makeText(this, "Delete clicked", Toast.LENGTH_SHORT).show());

        backIv.setOnClickListener(v -> finish());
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