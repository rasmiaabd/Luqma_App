package com.example.luqma_app;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout emailInputLayout, passwordInputLayout;
    private TextInputEditText emailEt, passwordEt;
    private MaterialButton loginBt;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        auth = FirebaseAuth.getInstance();

        emailInputLayout = findViewById(R.id.emailInputLayout);
        passwordInputLayout = findViewById(R.id.passwordInputLayout);
        emailEt = findViewById(R.id.emailEt);
        passwordEt = findViewById(R.id.passwordEt);
        loginBt = findViewById(R.id.loginBt);
        TextView forgotTv = findViewById(R.id.forgotTv);
        TextView registerTv = findViewById(R.id.registerTv);

        clearErrorOnTyping(emailEt, emailInputLayout);
        clearErrorOnTyping(passwordEt, passwordInputLayout);

        loginBt.setOnClickListener(v -> login());
        forgotTv.setOnClickListener(v ->
                startActivity(new Intent(this, ForgotPasswordActivity.class)));
        registerTv.setOnClickListener(v ->
                startActivity(new Intent(this, SignUpActivity.class)));
    }

    private void login() {
        String email = emailEt.getText().toString().trim();
        String password = passwordEt.getText().toString();

        if (email.isEmpty()) {
            emailInputLayout.setError("This field is required");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInputLayout.setError("Please enter a valid email");
            return;
        }
        if (password.isEmpty()) {
            passwordInputLayout.setError("This field is required");
            return;
        }

        loginBt.setEnabled(false);

        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    loginBt.setEnabled(true);
                    if (task.isSuccessful()) {
                        Intent intent = new Intent(this, ProfileActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                    } else if (task.getException() instanceof FirebaseNetworkException) {
                        Toast.makeText(this, "No internet connection", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Email or password is incorrect", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void clearErrorOnTyping(TextInputEditText field, TextInputLayout layout) {
        field.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                layout.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }
}