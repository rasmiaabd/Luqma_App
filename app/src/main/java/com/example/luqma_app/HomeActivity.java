package com.example.luqma_app;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.chip.Chip;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    private static final int QUICK_MAX_MINUTES = 30;

    private final List<Recipe> allRecipes = new ArrayList<>();
    private RecipeAdapter adapter;
    private TabLayout categoryTabLayout;
    private RecyclerView recipesRv;
    private TextView statusTv;
    private TextInputEditText searchEt;
    private Chip quickChip;
    private Chip budgetChip;
    private TextView clearFiltersTv;
    private ProgressBar loadingPb;
    private SwipeRefreshLayout swipeRefresh;

    private String selectedCategory = "sweet";
    private String searchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        ImageButton profileIb = findViewById(R.id.profileIb);
        categoryTabLayout = findViewById(R.id.categoryTabLayout);
        recipesRv = findViewById(R.id.recipesRv);
        statusTv = findViewById(R.id.statusTv);
        FloatingActionButton addRecipeFab = findViewById(R.id.addRecipeFab);
        searchEt = findViewById(R.id.searchEt);
        quickChip = findViewById(R.id.quickChip);
        budgetChip = findViewById(R.id.budgetChip);
        clearFiltersTv = findViewById(R.id.clearFiltersTv);
        loadingPb = findViewById(R.id.loadingPb);
        swipeRefresh = findViewById(R.id.swipeRefresh);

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

        searchEt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s.toString().trim().toLowerCase(Locale.ROOT);
                applyFilter();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        quickChip.setOnCheckedChangeListener((chip, isChecked) -> applyFilter());
        budgetChip.setOnCheckedChangeListener((chip, isChecked) -> applyFilter());

        clearFiltersTv.setOnClickListener(v -> {
            searchEt.setText("");
            quickChip.setChecked(false);
            budgetChip.setChecked(false);
            applyFilter();
        });

        // Pull down to refresh the recipes
        swipeRefresh.setColorSchemeResources(R.color.orange_primary);
        swipeRefresh.setOnChildScrollUpCallback((parent, child) -> recipesRv.canScrollVertically(-1));
        swipeRefresh.setOnRefreshListener(this::loadRecipes);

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
            swipeRefresh.setRefreshing(false);
            loadingPb.setVisibility(View.GONE);
            recipesRv.setVisibility(View.GONE);
            statusTv.setVisibility(View.VISIBLE);
            statusTv.setText("No connection, check your internet");
            return;
        }

        // Show the loading circle only when the list is empty
        if (allRecipes.isEmpty() && !swipeRefresh.isRefreshing()) {
            statusTv.setVisibility(View.GONE);
            loadingPb.setVisibility(View.VISIBLE);
        }

        FirebaseFirestore.getInstance()
                .collection("recipes")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    loadingPb.setVisibility(View.GONE);
                    swipeRefresh.setRefreshing(false);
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
                    Collections.sort(allRecipes, (a, b) -> Long.compare(b.getCreatedAt(), a.getCreatedAt()));
                    applyFilter();
                })
                .addOnFailureListener(e -> {
                    loadingPb.setVisibility(View.GONE);
                    swipeRefresh.setRefreshing(false);
                    recipesRv.setVisibility(View.GONE);
                    statusTv.setVisibility(View.VISIBLE);
                    statusTv.setText(isNetworkAvailable()
                            ? "Failed to load recipes"
                            : "No connection, check your internet");
                });
    }

    private void applyFilter() {
        boolean quickOn = quickChip.isChecked();
        boolean budgetOn = budgetChip.isChecked();
        boolean anyFilter = !searchQuery.isEmpty() || quickOn || budgetOn;

        clearFiltersTv.setVisibility(anyFilter ? View.VISIBLE : View.GONE);

        List<Recipe> filtered = new ArrayList<>();
        for (Recipe recipe : allRecipes) {
            String cat = recipe.getCategory();
            if (cat == null || !selectedCategory.equalsIgnoreCase(cat.trim())) continue;

            if (!searchQuery.isEmpty()) {
                String title = recipe.getTitle() == null ? "" : recipe.getTitle().toLowerCase(Locale.ROOT);
                if (!title.contains(searchQuery)) continue;
            }

            if (quickOn && recipe.getPrepTime() > QUICK_MAX_MINUTES) continue;

            if (budgetOn && !recipe.isBudget()) continue;

            filtered.add(recipe);
        }

        adapter.setRecipes(filtered);

        if (filtered.isEmpty()) {
            recipesRv.setVisibility(View.GONE);
            statusTv.setVisibility(View.VISIBLE);
            statusTv.setText(anyFilter
                    ? "No recipes found, try another word"
                    : "No " + selectedCategory + " recipes found");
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