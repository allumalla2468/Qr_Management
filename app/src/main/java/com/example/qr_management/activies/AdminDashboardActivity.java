package com.example.qr_management.activies;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.*;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.qr_management.api.ApiService;
import com.example.qr_management.api.RetrofitClient;
import com.example.qr_management.databinding.ActivityAdminDashboardBinding;
import com.example.qr_management.model.*;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminDashboardActivity extends AppCompatActivity {
    ActivityAdminDashboardBinding binding;
    ApiService apiService;
//    private String selectedImageUri = "";
//
//    private final ActivityResultLauncher<Intent> imagePickerLauncher =
//            registerForActivityResult(
//                    new ActivityResultContracts.StartActivityForResult(),
//                    result -> {
//
//                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
//
//                            Uri imageUri = result.getData().getData();
//
//                            // show preview
//                            binding.imgAuthor.setImageURI(imageUri);
//
//                            // save uri string
//                            selectedImageUri = imageUri.toString();
//
//                            binding.tvSelectImage.setText("Image Selected");
//                        }
//                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        binding = ActivityAdminDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        apiService = RetrofitClient.getClient().create(ApiService.class);

        binding.btnAddBook.setOnClickListener(v -> addBook());
        binding.btnAddStudent.setOnClickListener(v -> addStudent());
//        binding.imgAuthor.setOnClickListener(v -> openGallery());
//        binding.tvSelectImage.setOnClickListener(v -> openGallery());
        binding.logout.setOnClickListener(v -> {

            startActivity(new Intent(this, LoginActivity.class));

        });

        binding.btnViewStudents.setOnClickListener(v -> {
            startActivity(new Intent(
                    this,
                    StudentListActivity.class));
        });

        binding.btnViewBooks.setOnClickListener(v -> {
            startActivity(new Intent(
                    this,
                    BookQrActivity.class));
        });


    }

    private void addBook() {

        AddBookRequest request = new AddBookRequest();

        request.title = binding.etBookTitle.getText().toString().trim();
        request.author = binding.etBookAuthor.getText().toString().trim();
        request.image = binding.etimage.getText().toString().trim();
//        request.image = selectedImageUri;   // ✅ REAL IMAGE VALUE
        request.stock = binding.etBookStock.getText().toString().trim();

        apiService.addBook(request).enqueue(new Callback<AddBookResponse>() {

            @Override
            public void onResponse(Call<AddBookResponse> call, Response<AddBookResponse> response) {

                clearBookFields();

                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(AdminDashboardActivity.this,
                            response.body().message,
                            Toast.LENGTH_SHORT).show();
                }

            }

            @Override
            public void onFailure(Call<AddBookResponse> call, Throwable t) {
                Toast.makeText(AdminDashboardActivity.this,
                        t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void addStudent() {

        AddStudentRequest request = new AddStudentRequest();
        request.name = binding.etStudentName.getText().toString();
        request.Department = binding.etDepartment.getText().toString();
        request.password = binding.etPassword.getText().toString();
        request.PhoneNumber = binding.etPhone.getText().toString();
        request.Email = binding.etEmail.getText().toString();

        apiService.addStudent(request).enqueue(new Callback<GetStudentsResponse>() {

            @Override
            public void onResponse(Call<GetStudentsResponse> call, Response<GetStudentsResponse> response) {

                if (response.body() != null) {
                    Toast.makeText(AdminDashboardActivity.this, response.body().message, Toast.LENGTH_SHORT).show();
                }
                else {
                    Toast.makeText(AdminDashboardActivity.this, "Mobile number already exist", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<GetStudentsResponse> call, Throwable t) {

                Toast.makeText(AdminDashboardActivity.this, t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void clearBookFields() {

        binding.etBookTitle.setText("");
        binding.etBookAuthor.setText("");
        binding.etimage.setText("");   // ✅ IMAGE URL CLEARED
        binding.etBookStock.setText("");

        // Optional: remove focus
        binding.etBookTitle.clearFocus();

        // If image preview enabled later
        // binding.imgAuthor.setImageResource(R.drawable.placeholder);
    }

//    private void openGallery() {
//
//        Intent intent = new Intent(Intent.ACTION_PICK);
//        intent.setType("image/*");
//        imagePickerLauncher.launch(intent);
//    }
}