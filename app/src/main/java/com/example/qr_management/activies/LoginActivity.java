package com.example.qr_management.activies;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.qr_management.R;
import com.example.qr_management.api.ApiService;
import com.example.qr_management.api.RetrofitClient;
import com.example.qr_management.databinding.ActivityLoginBinding;
import com.example.qr_management.model.LoginRequest;
import com.example.qr_management.model.LoginResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    ActivityLoginBinding binding;
    ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        apiService = RetrofitClient.getClient().create(ApiService.class);

        binding.btnLogin.setOnClickListener(v -> loginUser());

        setupPasswordVisibility();
    }

    private void loginUser() {

        String name = binding.etUserId.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        if (name.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Enter UserId & Password", Toast.LENGTH_SHORT).show();
            return;
        }

        // ✅ Show Loader
        showLoader();

        LoginRequest request = new LoginRequest();
        request.PhoneNumber = name;
        request.password = password;

        apiService.login(request).enqueue(new Callback<LoginResponse>() {

            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {

                // ✅ Hide Loader
                hideLoader();

                if (response.body() != null) {

                    LoginResponse res = response.body();

                    String role = res.user.role;
                    String userName = res.user.name;
                    String userId = res.user.id;

                    Log.d("Role", role);

                    // Save in SharedPreferences
                    SharedPreferences pref = getSharedPreferences("library", MODE_PRIVATE);

                    SharedPreferences.Editor editor = pref.edit();
                    editor.clear();

                    editor.putString("user_id", userId);
                    editor.putString("name", userName);
                    editor.putString("role", role);

                    editor.apply();

                    // ROLE BASED NAVIGATION
                    if (role.equalsIgnoreCase("admin")) {

                        Toast.makeText(LoginActivity.this, "Admin Login Success", Toast.LENGTH_SHORT).show();

                        startActivity(new Intent(LoginActivity.this, AdminDashboardActivity.class));

                    } else if (role.equalsIgnoreCase("stundent") || role.equalsIgnoreCase("student")) {

                        Toast.makeText(LoginActivity.this, "User Login Success", Toast.LENGTH_SHORT).show();

                        startActivity(new Intent(LoginActivity.this, UserDashboardActivity.class));
                    }

                    finish();

                } else {
                    Toast.makeText(LoginActivity.this, "Login Failed", Toast.LENGTH_SHORT).show();

                    Log.d("Error", response.message());
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {

                // ✅ Hide Loader
                hideLoader();

                Log.d("Error", t.getMessage());

                Toast.makeText(LoginActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    // ===========================
    // LOADER METHODS
    // ===========================

    private void showLoader() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnLogin.setEnabled(false);
    }

    private void hideLoader() {
        binding.progressBar.setVisibility(View.GONE);
        binding.btnLogin.setEnabled(true);
    }

    // ===========================
    // PASSWORD VISIBILITY
    // ===========================

    private void setupPasswordVisibility() {

        final boolean[] isPasswordVisible = {false};

        binding.etPassword.setOnTouchListener((v, event) -> {

            final int DRAWABLE_RIGHT = 2;

            if (event.getAction() == MotionEvent.ACTION_UP) {

                if (event.getRawX() >= (binding.etPassword.getRight() - binding.etPassword.getCompoundDrawables()[DRAWABLE_RIGHT].getBounds().width())) {

                    if (isPasswordVisible[0]) {

                        binding.etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

                        binding.etPassword.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_baseline_visibility_24, 0);

                    } else {

                        binding.etPassword.setInputType(InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);

                        binding.etPassword.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_baseline_visibility_off_24, 0);
                    }

                    isPasswordVisible[0] = !isPasswordVisible[0];
                    binding.etPassword.setSelection(binding.etPassword.getText().length());

                    return true;
                }
            }
            return false;
        });
    }
}