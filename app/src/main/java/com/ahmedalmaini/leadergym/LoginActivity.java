package com.ahmedalmaini.leadergym;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.ahmedalmaini.leadergym.data.DataStore;
import com.ahmedalmaini.leadergym.model.AppUser;
import com.ahmedalmaini.leadergym.util.Validation;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private TextView tvError;
    private DataStore dataStore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dataStore = new DataStore(this);

        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        tvError = findViewById(R.id.tvLoginError);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvGoRegister = findViewById(R.id.tvGoRegister);
        TextView tvMode = findViewById(R.id.tvDataMode);
        tvMode.setText(dataStore.getModeLabel());

        btnLogin.setOnClickListener(v -> attemptLogin());
        tvGoRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        String email = textOf(etEmail);
        String password = textOf(etPassword);
        tvError.setVisibility(View.GONE);
        tilEmail.setError(null);
        tilPassword.setError(null);

        boolean valid = true;
        if (!Validation.isValidEmail(email)) {
            tilEmail.setError("Enter a valid email address.");
            valid = false;
        }
        if (Validation.isEmptyField(password)) {
            tilPassword.setError("Password is required.");
            valid = false;
        }
        if (!valid) {
            return;
        }

        dataStore.login(email, password, new DataStore.AuthCallback() {
            @Override
            public void onSuccess(AppUser user) {
                Toast.makeText(LoginActivity.this,
                        "Welcome, " + user.getFullName(), Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(LoginActivity.this, AdminActivity.class);
                intent.putExtra("user_name", user.getFullName());
                intent.putExtra("user_email", user.getEmail());
                intent.putExtra("user_role", user.getRole());
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(String message) {
                tvError.setText(message);
                tvError.setVisibility(View.VISIBLE);
            }
        });
    }

    private String textOf(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }
}
