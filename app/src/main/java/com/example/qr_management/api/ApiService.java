package com.example.qr_management.api;


import com.example.qr_management.model.AddBookRequest;
import com.example.qr_management.model.AddBookResponse;
import com.example.qr_management.model.AddStudentRequest;
import com.example.qr_management.model.GetStudentsResponse;
import com.example.qr_management.model.GetBooksResponse;
import com.example.qr_management.model.HistoryResponse;
import com.example.qr_management.model.IssueBookRequest;
import com.example.qr_management.model.IssueResponse;
import com.example.qr_management.model.LoginRequest;
import com.example.qr_management.model.LoginResponse;
import com.example.qr_management.model.ReturnBookRequest;
import com.example.qr_management.model.ReturnResponse;

import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    @POST("login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @GET("getbooks")
    Call<GetBooksResponse> getBooks();


    @POST("addbook")
    Call<AddBookResponse> addBook(@Body AddBookRequest request);

    @POST("register") // add student
    Call<GetStudentsResponse> addStudent(@Body AddStudentRequest request);

    @POST("issuebook")
    Call<IssueResponse> issueBook(@Body IssueBookRequest request);

    @POST("returnbook")
    Call<ReturnResponse> returnBook(@Body ReturnBookRequest request);

    @GET("getstudents")
    Call<GetStudentsResponse> getStudents();

    @GET("user/{id}/history")
    Call<HistoryResponse> getHistory(@Path("id") String studentId);
}