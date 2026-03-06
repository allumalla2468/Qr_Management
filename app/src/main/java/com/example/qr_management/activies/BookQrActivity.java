package com.example.qr_management.activies;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import com.example.qr_management.R;
import com.example.qr_management.adapter.BookAdapter;
import com.example.qr_management.adapter.BookQrAdapter;
import com.example.qr_management.adapter.StudentAdapter;
import com.example.qr_management.api.ApiService;
import com.example.qr_management.api.RetrofitClient;
import com.example.qr_management.databinding.ActivityBookQrBinding;
import com.example.qr_management.databinding.ActivityStudentListBinding;
import com.example.qr_management.model.Book;
import com.example.qr_management.model.GetBooksResponse;
import com.example.qr_management.model.GetStudentsResponse;
import com.example.qr_management.model.Student;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BookQrActivity extends AppCompatActivity {

    ActivityBookQrBinding binding;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBookQrBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.recyclerbooks.setLayoutManager(
                new LinearLayoutManager(this));

        loadBooks();
    }


    private void loadBooks(){

        ApiService api = RetrofitClient.getClient().create(ApiService.class);

        api.getBooks().enqueue(new Callback<GetBooksResponse>() {

            @Override
            public void onResponse(Call<GetBooksResponse> call,
                                   Response<GetBooksResponse> response) {

                if(response.body()!=null &&
                        response.body().books != null){

                    // ✅ GET DATA FROM API
                    List<Book> books = response.body().books;

                    Log.d("Books_data", books.toString());

                    BookQrAdapter adapter =
                            new BookQrAdapter(
                                    BookQrActivity.this,
                                    books);

                    binding.recyclerbooks.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<GetBooksResponse> call,
                                  Throwable t) {

                Toast.makeText(BookQrActivity.this,
                        t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

}