package com.example.luqma_app;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuth;

public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputLayout emailInputLayout;
    private TextInputEditText emailEt;
    private TextView infoTv;
    private MaterialButton sendBt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        emailInputLayout = findViewById(R.id.emailInputLayout);
        emailEt = findViewById(R.id.emailEt);
        infoTv = findViewById(R.id.infoTv);
        sendBt = findViewById(R.id.sendBt);
        ImageView backIv = findViewById(R.id.backIv);

        emailEt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                emailInputLayout.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        sendBt.setOnClickListener(v -> sendResetLink());
        backIv.setOnClickListener(v -> finish());
    }

    private void sendResetLink() {
        String email = emailEt.getText().toString().trim();

        if (email.isEmpty()) {
            emailInputLayout.setError("This field is required");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInputLayout.setError("Please enter a valid email");
            return;
        }

        sendBt.setEnabled(false);

        FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    sendBt.setEnabled(true);
                    if (task.getException() instanceof FirebaseNetworkException) {
                        Toast.makeText(this, "No internet connection", Toast.LENGTH_SHORT).show();
                    } else {
                        infoTv.setVisibility(View.VISIBLE);
                    }
                });
    }
}