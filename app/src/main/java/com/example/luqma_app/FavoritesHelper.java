package com.example.luqma_app;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class FavoritesHelper {

    private final FirebaseFirestore db;
    private final FirebaseAuth auth;

    public interface FavoriteCallback {
        void onResult(boolean isFav);
    }

    public interface FetchFavoritesCallback {
        void onRecipesFetched(List<Recipe> favoriteRecipes);
    }

    public FavoritesHelper() {
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
    }

    public void addFavorite(String recipeId) {
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null || recipeId == null) return;

        String userId = currentUser.getUid();

        Map<String, Object> favoriteData = new HashMap<>();
        favoriteData.put("recipeId", recipeId);
        favoriteData.put("addedAt", FieldValue.serverTimestamp());

        db.collection("users")
                .document(userId)
                .collection("favorites")
                .document(recipeId)
                .set(favoriteData);
    }

    public void removeFavorite(String recipeId) {
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null || recipeId == null) return;

        String userId = currentUser.getUid();

        db.collection("users")
                .document(userId)
                .collection("favorites")
                .document(recipeId)
                .delete();
    }

    public void isFavorite(String recipeId, FavoriteCallback callback) {
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null || recipeId == null) {
            if (callback != null) callback.onResult(false);
            return;
        }

        String userId = currentUser.getUid();

        db.collection("users")
                .document(userId)
                .collection("favorites")
                .document(recipeId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (callback != null) {
                        callback.onResult(documentSnapshot.exists());
                    }
                })
                .addOnFailureListener(e -> {
                    if (callback != null) {
                        callback.onResult(false);
                    }
                });
    }


    public void getFavoriteRecipes(FetchFavoritesCallback callback) {
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null) {
            if (callback != null) callback.onRecipesFetched(new ArrayList<>());
            return;
        }

        String userId = currentUser.getUid();

        db.collection("users")
                .document(userId)
                .collection("favorites")
                .orderBy("addedAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (querySnapshot.isEmpty()) {
                        if (callback != null) callback.onRecipesFetched(new ArrayList<>());
                        return;
                    }

                    List<String> recipeIds = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        String rId = doc.getString("recipeId");
                        if (rId != null) {
                            recipeIds.add(rId);
                        }
                    }

                    if (recipeIds.isEmpty()) {
                        if (callback != null) callback.onRecipesFetched(new ArrayList<>());
                        return;
                    }

                    List<Recipe> favoriteRecipes = new ArrayList<>();
                    AtomicInteger counter = new AtomicInteger(0);
                    int total = recipeIds.size();

                    for (String rId : recipeIds) {
                        db.collection("recipes").document(rId).get()
                                .addOnSuccessListener(recipeDoc -> {
                                    if (recipeDoc.exists()) {
                                        Recipe recipe = recipeDoc.toObject(Recipe.class);
                                        if (recipe != null) {
                                            recipe.setId(recipeDoc.getId());
                                            favoriteRecipes.add(recipe);
                                        }
                                    } else {
                                        removeFavorite(rId);
                                    }

                                    if (counter.incrementAndGet() == total) {
                                        if (callback != null) {
                                            callback.onRecipesFetched(favoriteRecipes);
                                        }
                                    }
                                })
                                .addOnFailureListener(e -> {
                                    if (counter.incrementAndGet() == total) {
                                        if (callback != null) {
                                            callback.onRecipesFetched(favoriteRecipes);
                                        }
                                    }
                                });
                    }
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onRecipesFetched(new ArrayList<>());
                });
    }
}
