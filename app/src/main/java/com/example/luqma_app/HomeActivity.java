package com.example.luqma_app;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private final List<Recipe> allRecipes = new ArrayList<>();
    private RecipeAdapter adapter;
    private TabLayout categoryTabLayout;
    private RecyclerView recipesRv;
    private TextView statusTv;
    private String selectedCategory = "sweet";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        ImageButton profileIb = findViewById(R.id.profileIb);
        categoryTabLayout = findViewById(R.id.categoryTabLayout);
        recipesRv = findViewById(R.id.recipesRv);
        statusTv = findViewById(R.id.statusTv);
        FloatingActionButton addRecipeFab = findViewById(R.id.addRecipeFab);

        TextView greetingTv = findViewById(R.id.greetingTv);
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null && user.getDisplayName() != null && !user.getDisplayName().isEmpty()) {
            greetingTv.setText("Hi, " + user.getDisplayName());
        }

        categoryTabLayout.addTab(categoryTabLayout.newTab().setText("Sweet"));
        categoryTabLayout.addTab(categoryTabLayout.newTab().setText("Savory"));

        adapter = new RecipeAdapter(new ArrayList<>(), recipe -> {
            Intent intent = new Intent(HomeActivity.this, RecipeDetailsActivity.class);
            intent.putExtra(RecipeDetailsActivity.EXTRA_RECIPE, recipe);
            startActivity(intent);
        });

        recipesRv.setLayoutManager(new LinearLayoutManager(this));
        recipesRv.setAdapter(adapter);

        categoryTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                selectedCategory = tab.getPosition() == 1 ? "savory" : "sweet";
                applyFilter();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) { }

            @Override
            public void onTabReselected(TabLayout.Tab tab) { }
        });

        addRecipeFab.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, AddRecipeActivity.class)));

        profileIb.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, ProfileActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecipes();
    }

    private void loadRecipes() {
        if (!isNetworkAvailable()) {
            recipesRv.setVisibility(View.GONE);
            statusTv.setVisibility(View.VISIBLE);
            statusTv.setText("No connection, check your internet");
            return;
        }

        FirebaseFirestore.getInstance()
                .collection("recipes")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    allRecipes.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        Recipe recipe = doc.toObject(Recipe.class);
                        if (recipe != null) {
                            if (recipe.getId() == null || recipe.getId().isEmpty()) {
                                recipe.setId(doc.getId());
                            }
                            allRecipes.add(recipe);
                        }
                    }
                    applyFilter();
                })
                .addOnFailureListener(e -> {
                    recipesRv.setVisibility(View.GONE);
                    statusTv.setVisibility(View.VISIBLE);
                    statusTv.setText(isNetworkAvailable()
                            ? "Failed to load recipes"
                            : "No connection, check your internet");
                });
    }

    private void applyFilter() {
        List<Recipe> filtered = new ArrayList<>();
        for (Recipe recipe : allRecipes) {
            String cat = recipe.getCategory();
            if (cat != null && selectedCategory.equalsIgnoreCase(cat.trim())) {
                filtered.add(recipe);
            }
        }

        adapter.setRecipes(filtered);

        if (filtered.isEmpty()) {
            recipesRv.setVisibility(View.GONE);
            statusTv.setVisibility(View.VISIBLE);
            statusTv.setText("No " + selectedCategory + " recipes found");
        } else {
            statusTv.setVisibility(View.GONE);
            recipesRv.setVisibility(View.VISIBLE);
        }
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        Network active = cm.getActiveNetwork();
        if (active == null) return false;
        NetworkCapabilities caps = cm.getNetworkCapabilities(active);
        return caps != null && (
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                        || caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                        || caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
        );
    }
}

