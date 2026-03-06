package com.example.qr_management.activies;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.qr_management.adapter.StudentAdapter;
import com.example.qr_management.api.ApiService;
import com.example.qr_management.api.RetrofitClient;
import com.example.qr_management.databinding.ActivityStudentListBinding;
import com.example.qr_management.model.GetStudentsResponse;
import com.example.qr_management.model.Student;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudentListActivity extends AppCompatActivity {

    ActivityStudentListBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityStudentListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.recyclerStudents.setLayoutManager(
                new LinearLayoutManager(this));

        loadStudents();
    }

    private void loadStudents(){

        ApiService api = RetrofitClient.getClient().create(ApiService.class);

        api.getStudents().enqueue(new Callback<GetStudentsResponse>() {

            @Override
            public void onResponse(Call<GetStudentsResponse> call,
                                   Response<GetStudentsResponse> response) {

                if(response.body()!=null){

                    // ✅ FILTER ONLY STUDENTS
                    List<Student> studentOnlyList = new ArrayList<>();

                    for(Student user : response.body().data){

                        if(user.role != null &&
                                user.role.equalsIgnoreCase("stundent") || user.role.equalsIgnoreCase("student")){

                            studentOnlyList.add(user);
                        }
                    }

                    StudentAdapter adapter =
                            new StudentAdapter(
                                    StudentListActivity.this,
                                    studentOnlyList);

                    binding.recyclerStudents.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<GetStudentsResponse> call,
                                  Throwable t) {

                Toast.makeText(StudentListActivity.this,
                        t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}