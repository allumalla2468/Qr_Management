package com.example.qr_management.adapter;

import android.content.Context;
import android.util.Log;
import android.view.*;
import android.widget.*;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.qr_management.R;
import com.example.qr_management.activies.QRScannerActivity;
import com.example.qr_management.api.*;
import com.example.qr_management.model.*;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.*;

import retrofit2.*;

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.ViewHolder> {

    Context context;
    List<Book> bookList;
    String studentId;

    public BookAdapter(Context context, List<Book> bookList, String studentId) {
        this.context = context;
        this.bookList = bookList;
        this.studentId = studentId;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_book, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        Book book = bookList.get(position);

        holder.tvTitle.setText(book.title);
        holder.tvAuthor.setText("Author : " + book.author);
        holder.tvStock.setText("Stock : " + book.stock);

        Glide.with(context)
                .load(book.image)
                .placeholder(R.drawable.ic_launcher_background)
                .into(holder.imgBook);

        int stock = Integer.parseInt(book.stock);

        if (stock <= 0) {
            holder.tvStatus.setText("Not Available");
            holder.tvStatus.setTextColor(
                    ContextCompat.getColor(context, R.color.red));
            holder.btnIssue.setEnabled(false);
        } else {
            holder.tvStatus.setText("Available");
            holder.tvStatus.setTextColor(
                    ContextCompat.getColor(context, R.color.green));
            holder.btnIssue.setEnabled(true);
        }

        ApiService api = RetrofitClient.getClient().create(ApiService.class);

        // ISSUE BOOK
        holder.btnIssue.setOnClickListener(v -> {

            showLoading(holder.btnIssue, "Issuing...");

            String date = new SimpleDateFormat(
                    "yyyy-MM-dd", Locale.getDefault()).format(new Date());

            IssueBookRequest request = new IssueBookRequest();
            request.bookId = book._id;
            request.studentId = studentId;
            request.issueDate = date;

            api.issueBook(request).enqueue(new Callback<IssueResponse>() {

                @Override
                public void onResponse(Call<IssueResponse> call,
                                       Response<IssueResponse> response) {

                    hideLoading(holder.btnIssue, "Issue");

                    Log.d("ISSUE_API", "CODE = " + response.code());

                    if (response.isSuccessful() && response.body() != null) {

                        int remaining = response.body().remainingStock;

                        holder.tvStock.setText("Stock : " + remaining);

                        if (remaining <= 0) {
                            holder.tvStatus.setText("Not Available");
                            holder.tvStatus.setTextColor(
                                    ContextCompat.getColor(context, R.color.red));
                            holder.btnIssue.setEnabled(false);
                        }

                        holder.btnReturn.setEnabled(true);

                    } else {

                        try {
                            String error = response.errorBody().string();

                            Log.e("ISSUE_ERROR", error);

                            Toast.makeText(context,
                                    "This book is already issued to the student " ,
                                    Toast.LENGTH_LONG).show();

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }

                @Override
                public void onFailure(Call<IssueResponse> call, Throwable t) {
                    hideLoading(holder.btnIssue, "Issue");
                    Toast.makeText(context, t.getMessage(),
                            Toast.LENGTH_SHORT).show();
                    Log.d("Somee",t.getMessage());
                }
            });
        });

        // RETURN BOOK
        holder.btnReturn.setOnClickListener(v -> {

            showLoading(holder.btnReturn, "Returning...");

            String date = new SimpleDateFormat(
                    "yyyy-MM-dd", Locale.getDefault()).format(new Date());

            ReturnBookRequest request = new ReturnBookRequest();
            request.bookId = book._id;
            request.studentId = studentId;
            request.returnDate = date;

            api.returnBook(request).enqueue(new Callback<ReturnResponse>() {

                @Override
                public void onResponse(Call<ReturnResponse> call,
                                       Response<ReturnResponse> response) {

                    hideLoading(holder.btnReturn, "Return");

                    Log.d("RETURN_API", "CODE = " + response.code());

                    if (response.isSuccessful() && response.body() != null) {

                        int updated = response.body().updatedStock;

                        holder.tvStock.setText("Stock : " + updated);

                        holder.tvStatus.setText("Available");
                        holder.tvStatus.setTextColor(
                                ContextCompat.getColor(context, R.color.green));

                        holder.btnIssue.setEnabled(true);
                        holder.btnReturn.setEnabled(false);

                    } else {

                        try {
                            String error = response.errorBody().string();

                            Log.e("RETURN_ERROR", error);

                            Toast.makeText(context,
                                    "No active issue record found",
                                    Toast.LENGTH_LONG).show();

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }

                @Override
                public void onFailure(Call<ReturnResponse> call, Throwable t) {
                    hideLoading(holder.btnReturn, "Return");
                    Toast.makeText(context, t.getMessage(),
                            Toast.LENGTH_LONG).show();
                    Log.d("Somee",t.getMessage());
                }
            });
        });
    }

    // LOADING FUNCTIONS
    private void showLoading(MaterialButton button, String text) {
        button.setEnabled(false);
        button.setText(text);
        button.setIconResource(R.drawable.loading_spinner);
    }

    private void hideLoading(MaterialButton button, String normalText) {
        button.setEnabled(true);
        button.setText(normalText);
        button.setIcon(null);
    }

    @Override
    public int getItemCount() {
        return bookList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvTitle, tvAuthor, tvStock, tvStatus;
        ImageView imgBook;
        MaterialButton btnIssue, btnReturn;

        public ViewHolder(View itemView) {
            super(itemView);

            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvAuthor = itemView.findViewById(R.id.tvAuthor);
            tvStock = itemView.findViewById(R.id.tvStock);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            imgBook = itemView.findViewById(R.id.imgBook);
            btnIssue = itemView.findViewById(R.id.btnIssue);
            btnReturn = itemView.findViewById(R.id.btnReturn);
        }
    }
}