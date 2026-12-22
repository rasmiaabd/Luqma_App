package com.example.luqma_app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            goToLogin();
            return;
        }

        TextView nameTv = findViewById(R.id.nameTv);
        TextView emailTv = findViewById(R.id.emailTv);
        ImageView backIv = findViewById(R.id.backIv);
        MaterialButton logoutBt = findViewById(R.id.logoutBt);

        String name = user.getDisplayName();
        nameTv.setText((name == null || name.isEmpty()) ? "LUQMA User" : name);
        emailTv.setText(user.getEmail());

        backIv.setOnClickListener(v -> finish());
        logoutBt.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            goToLogin();
        });
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}