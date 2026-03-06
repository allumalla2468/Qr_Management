package com.example.qr_management.activies;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.qr_management.R;
import com.example.qr_management.adapter.HistoryAdapter;
import com.example.qr_management.api.ApiService;
import com.example.qr_management.api.RetrofitClient;
import com.example.qr_management.databinding.ActivityHistoryBinding;
import com.example.qr_management.model.HistoryResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HistoryActivity extends AppCompatActivity {

    ActivityHistoryBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.backIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(HistoryActivity.this,UserDashboardActivity.class);
                startActivity(intent);

            }
        });

        binding.recyclerHistory.setLayoutManager(
                new LinearLayoutManager(this));

        String studentId =
                getIntent().getStringExtra("studentId");

        loadHistory(studentId);
    }

    private void loadHistory(String studentId) {

        ApiService api =
                RetrofitClient.getClient().create(ApiService.class);

        api.getHistory(studentId)
                .enqueue(new Callback<HistoryResponse>() {

                    @Override
                    public void onResponse(Call<HistoryResponse> call,
                                           Response<HistoryResponse> response) {

                        Log.d("API_CODE", "Code = " + response.code());

                        if (response.body() != null) {

                            Log.d("HISTORY_SIZE",
                                    "Size = " + response.body().history.size());

                            HistoryAdapter adapter =
                                    new HistoryAdapter(
                                            HistoryActivity.this,
                                            response.body().history);

                            binding.recyclerHistory.setAdapter(adapter);
                        } else {
                            Log.d("API_NULL", "Response body is null");
                        }
                    }

                    @Override
                    public void onFailure(Call<HistoryResponse> call, Throwable t) {
                        Log.d("Error", t.getMessage());
                        System.out.println(t.getMessage());
                        Toast.makeText(HistoryActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}