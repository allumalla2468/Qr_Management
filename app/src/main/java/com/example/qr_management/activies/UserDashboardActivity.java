package com.example.qr_management.activies;

import androidx.appcompat.app.AppCompatActivity;

import android.content.SharedPreferences;
import android.os.Bundle;

import com.example.qr_management.R;


import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.qr_management.R;
import com.example.qr_management.adapter.BookAdapter;
import com.example.qr_management.api.ApiService;
import com.example.qr_management.api.RetrofitClient;
import com.example.qr_management.databinding.ActivityUserDashboardBinding;
import com.example.qr_management.model.GetBooksResponse;
import com.example.qr_management.activies.QRScannerActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserDashboardActivity extends AppCompatActivity {
    ActivityUserDashboardBinding binding;
    SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        binding = ActivityUserDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sharedPreferences = getSharedPreferences("library", MODE_PRIVATE);
        String studentId = sharedPreferences.getString("user_id", "");

        binding.recyclerBooks.setLayoutManager(new LinearLayoutManager(this));

        binding.imgScanner.setOnClickListener(v -> {
            startActivity(new Intent(this, QRScannerActivity.class));
        });
        binding.logout.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
        });

        binding.btnHistory.setOnClickListener(v -> {



            Intent intent = new Intent(
                    UserDashboardActivity.this,
                    HistoryActivity.class);

            intent.putExtra("studentId", studentId);
            startActivity(intent);
        });


        loadBooks();
    }

    private void loadBooks() {
        ApiService api = RetrofitClient.getClient().create(ApiService.class);
        api.getBooks().enqueue(new Callback<GetBooksResponse>() {

            @Override
            public void onResponse(Call<GetBooksResponse> call, Response<GetBooksResponse> response) {

                if (response.body() != null) {
                    String studentId = sharedPreferences.getString("user_id", "");

                    BookAdapter adapter = new BookAdapter(
                            UserDashboardActivity.this,
                            response.body().books,
                            studentId);
                    Log.d("Books_data ",adapter.toString());

                    binding.recyclerBooks.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<GetBooksResponse> call, Throwable t) {
                Toast.makeText(UserDashboardActivity.this, t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}