package com.example.luqma_app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ProfileActivity extends AppCompatActivity {

    private final List<Recipe> myRecipes = new ArrayList<>();
    private RecipeAdapter adapter;
    private TextView emptyTv, myRecipesTitleTv;
    private FirebaseUser user;


    private FirebaseFirestore db = FirebaseFirestore.getInstance();

    private FirebaseAuth mAuth = FirebaseAuth.getInstance();





    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            goToLogin();
            return;
        }

        TextView nameTv = findViewById(R.id.nameTv);
        TextView emailTv = findViewById(R.id.emailTv);
        ImageView backIv = findViewById(R.id.backIv);
        ImageView logoutIv = findViewById(R.id.logoutIv);
        MaterialButton addRecipeBt = findViewById(R.id.addRecipeBt);
        RecyclerView myRecipesRv = findViewById(R.id.myRecipesRv);
        emptyTv = findViewById(R.id.emptyTv);
        myRecipesTitleTv = findViewById(R.id.myRecipesTitleTv);

        String name = user.getDisplayName();
        nameTv.setText((name == null || name.isEmpty()) ? "LUQMA User" : name);
        emailTv.setText(user.getEmail());

        adapter = new RecipeAdapter(myRecipes, recipe -> {
            Intent intent = new Intent(this, RecipeDetailsActivity.class);
            intent.putExtra(RecipeDetailsActivity.EXTRA_RECIPE, recipe);
            startActivity(intent);
        });
        myRecipesRv.setLayoutManager(new LinearLayoutManager(this));
        myRecipesRv.setAdapter(adapter);

        backIv.setOnClickListener(v -> finish());
        addRecipeBt.setOnClickListener(v ->
                startActivity(new Intent(this, AddRecipeActivity.class)));
        logoutIv.setOnClickListener(v -> confirmLogout());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (user != null) loadMyRecipes();
    }

    private void loadMyRecipes() {
        if (mAuth.getCurrentUser() == null) return;

        String currentUserId = mAuth.getCurrentUser().getUid();

        db.collection("recipes")
                .whereEqualTo("userId", currentUserId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Recipe> myRecipesList = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Recipe recipe = doc.toObject(Recipe.class);
                        if (recipe != null) {
                            myRecipesList.add(recipe);
                        }
                    }
                    Collections.sort(myRecipesList, (a, b) -> Long.compare(b.getCreatedAt(), a.getCreatedAt()));
                    myRecipes.clear();
                    myRecipes.addAll(myRecipesList);
                    showRecipes();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(ProfileActivity.this, "Failed to load my recipes: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }


    private void showRecipes() {
        adapter.notifyDataSetChanged();
        myRecipesTitleTv.setText("My Recipes (" + myRecipes.size() + ")");
        emptyTv.setVisibility(myRecipes.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Log Out")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Log Out", (dialog, which) -> {
                    FirebaseAuth.getInstance().signOut();
                    goToLogin();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Sample data for testing until saving to Firestore is ready
    private List<Recipe> sampleRecipes() {
        List<Recipe> list = new ArrayList<>();
        long now = System.currentTimeMillis();
        list.add(new Recipe("1", user.getUid(), "French Toast with Berries", "sweet", 20, true,
                "Soft French toast with fresh berries and honey.",
                "4 slices of bread\n2 eggs\n1/2 cup milk\n1 tbsp butter\n1 cup berries\n2 tbsp honey",
                "Whisk the eggs and milk.\nDip the bread in the mixture.\nCook in butter until golden.\nTop with berries and honey.",
                "", "https://images.unsplash.com/photo-1484723091739-30a097e8f929?w=800", now, now));
        list.add(new Recipe("2", user.getUid(), "Chicken Salad", "savory", 15, false,
                "Fresh salad with grilled chicken.",
                "1 chicken breast\n2 cups lettuce\n1 tomato\n1 cucumber\n2 tbsp olive oil",
                "Grill the chicken and slice it.\nChop the vegetables.\nMix everything with olive oil.",
                "", "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=800", now, now));
        return list;
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}