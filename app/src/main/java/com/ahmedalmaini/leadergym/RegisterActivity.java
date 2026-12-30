package com.ahmedalmaini.leadergym;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.ahmedalmaini.leadergym.data.DataStore;
import com.ahmedalmaini.leadergym.model.AppUser;
import com.ahmedalmaini.leadergym.util.Validation;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;


public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilName, tilEmail, tilPhone, tilPassword, tilConfirm;
    private TextInputEditText etName, etEmail, etPhone, etPassword, etConfirm;
    private Spinner spinnerRole;
    private TextView tvError;
    private DataStore dataStore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dataStore = new DataStore(this);

        tilName = findViewById(R.id.tilName);
        tilEmail = findViewById(R.id.tilEmail);
        tilPhone = findViewById(R.id.tilPhone);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirm = findViewById(R.id.tilConfirm);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);
        spinnerRole = findViewById(R.id.spinnerRole);
        tvError = findViewById(R.id.tvRegisterError);
        Button btnRegister = findViewById(R.id.btnRegister);
        TextView tvGoLogin = findViewById(R.id.tvGoLogin);

        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"Member", "Admin"});
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(roleAdapter);

        btnRegister.setOnClickListener(v -> attemptRegister());
        tvGoLogin.setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        final String name = textOf(etName);
        final String email = textOf(etEmail);
        final String phone = textOf(etPhone);
        final String password = textOf(etPassword);
        String confirm = textOf(etConfirm);
        final String role = String.valueOf(spinnerRole.getSelectedItem());

        tvError.setVisibility(View.GONE);
        tilName.setError(null);
        tilEmail.setError(null);
        tilPhone.setError(null);
        tilPassword.setError(null);
        tilConfirm.setError(null);

        boolean valid = true;
        if (Validation.isEmptyField(name)) {
            tilName.setError("Full name is required.");
            valid = false;
        }
        if (!Validation.isValidEmail(email)) {
            tilEmail.setError("Enter a valid email address.");
            valid = false;
        }
        if (!Validation.isValidPhone(phone)) {
            tilPhone.setError("Enter a valid 8-digit phone number.");
            valid = false;
        }
        if (!Validation.isValidPassword(password)) {
            tilPassword.setError("Password must be at least 6 characters.");
            valid = false;
        }
        if (!confirm.equals(password)) {
            tilConfirm.setError("Passwords do not match.");
            valid = false;
        }
        if (!valid) {
            return;
        }

        dataStore.register(name, email, phone, password, role, new DataStore.AuthCallback() {
            @Override
            public void onSuccess(AppUser user) {
                Toast.makeText(RegisterActivity.this,
                        "Account created. Please login.", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(RegisterActivity.this, AdminActivity.class);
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
