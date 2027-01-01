package com.example.luqma_app;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class FavoritesHelper {

    private final FirebaseFirestore db;
    private final FirebaseAuth auth;

    public interface FavoriteCallback {
        void onResult(boolean isFav);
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
}
