package com.example.qr_management.adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.qr_management.R;
import com.example.qr_management.model.Book;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;

import java.util.List;

public class BookQrAdapter extends RecyclerView.Adapter<BookQrAdapter.ViewHolder> {

    Context context;
    List<Book> bookList;

    public BookQrAdapter(Context context, List<Book> bookList) {
        this.context = context;
        this.bookList = bookList;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_book_qr, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        Book book = bookList.get(position);

        // TEXT DATA
        holder.tvTitle.setText(book.title);
        holder.tvAuthor.setText("Author : " + book.author);
        holder.tvStock.setText("Stock : " + book.stock);

        // IMAGE LOAD
        Glide.with(context)
                .load(book.image)
                .placeholder(R.drawable.ic_launcher_background)
                .into(holder.imgBook);

        // STATUS
        int stock = Integer.parseInt(book.stock);

        if (stock <= 0) {
            holder.tvStatus.setText("Not Available");
            holder.tvStatus.setTextColor(
                    ContextCompat.getColor(context, R.color.red));
        } else {
            holder.tvStatus.setText("Available");
            holder.tvStatus.setTextColor(
                    ContextCompat.getColor(context, R.color.green));
        }

        // ✅ QR DATA
        String qrData =
                "BookId: " + book._id + "\n" +
                        "Title: " + book.title + "\n" +
                        "Author: " + book.author + "\n" +
                        "Stock: " + book.stock;

        Bitmap qrBitmap = generateQR(qrData);

        holder.imgQR.setImageBitmap(qrBitmap);
    }

    @Override
    public int getItemCount() {
        return bookList.size();
    }

    // ✅ QR GENERATOR
    private Bitmap generateQR(String text) {

        try {

            BitMatrix bitMatrix =
                    new MultiFormatWriter().encode(
                            text,
                            BarcodeFormat.QR_CODE,
                            300,
                            300);

            int width = bitMatrix.getWidth();
            int height = bitMatrix.getHeight();

            Bitmap bitmap =
                    Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);

            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {

                    bitmap.setPixel(
                            x,
                            y,
                            bitMatrix.get(x, y)
                                    ? Color.BLACK
                                    : Color.WHITE);
                }
            }

            return bitmap;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvTitle, tvAuthor, tvStock, tvStatus;
        ImageView imgBook, imgQR;

        public ViewHolder(View itemView) {
            super(itemView);

            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvAuthor = itemView.findViewById(R.id.tvAuthor);
            tvStock = itemView.findViewById(R.id.tvStock);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            imgBook = itemView.findViewById(R.id.imgBook);
            imgQR = itemView.findViewById(R.id.imgQR);
        }
    }
}