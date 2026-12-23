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
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

public class SignUpActivity extends AppCompatActivity {

    private TextInputLayout nameInputLayout, emailInputLayout, passwordInputLayout;
    private TextInputEditText nameEt, emailEt, passwordEt;
    private MaterialButton createBt;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        auth = FirebaseAuth.getInstance();

        nameInputLayout = findViewById(R.id.nameInputLayout);
        emailInputLayout = findViewById(R.id.emailInputLayout);
        passwordInputLayout = findViewById(R.id.passwordInputLayout);
        nameEt = findViewById(R.id.nameEt);
        emailEt = findViewById(R.id.emailEt);
        passwordEt = findViewById(R.id.passwordEt);
        createBt = findViewById(R.id.createBt);
        TextView loginTv = findViewById(R.id.loginTv);

        clearErrorOnTyping(nameEt, nameInputLayout);
        clearErrorOnTyping(emailEt, emailInputLayout);
        clearErrorOnTyping(passwordEt, passwordInputLayout);

        createBt.setOnClickListener(v -> signUp());
        loginTv.setOnClickListener(v -> finish());
    }

    private void signUp() {
        String name = nameEt.getText().toString().trim();
        String email = emailEt.getText().toString().trim();
        String password = passwordEt.getText().toString();

        if (name.isEmpty()) {
            nameInputLayout.setError("This field is required");
            return;
        }
        if (email.isEmpty()) {
            emailInputLayout.setError("This field is required");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInputLayout.setError("Please enter a valid email");
            return;
        }
        if (password.length() < 8) {
            passwordInputLayout.setError("Password must be at least 8 characters");
            return;
        }

        createBt.setEnabled(false);

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = auth.getCurrentUser();

                        UserProfileChangeRequest profile = new UserProfileChangeRequest.Builder()
                                .setDisplayName(name)
                                .build();

                        user.updateProfile(profile).addOnCompleteListener(t -> {
                            user.sendEmailVerification();
                            Toast.makeText(this,
                                    "Account created. Check your email to verify it",
                                    Toast.LENGTH_LONG).show();

                            Intent intent = new Intent(this, ProfileActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                        });
                    } else {
                        createBt.setEnabled(true);
                        Exception e = task.getException();
                        if (e instanceof FirebaseAuthUserCollisionException) {
                            emailInputLayout.setError("This email is already registered");
                        } else if (e instanceof FirebaseNetworkException) {
                            Toast.makeText(this, "No internet connection", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                        }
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