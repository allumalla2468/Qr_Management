package com.example.qr_management.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.*;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.qr_management.R;
import com.example.qr_management.model.Student;
import android.graphics.Bitmap;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;

import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.ViewHolder> {

    Context context;
    List<Student> studentList;
    ImageView imgQR;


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
                            bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE);
                }
            }

            return bitmap;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


    public StudentAdapter(Context context, List<Student> studentList) {
        this.context = context;
        this.studentList = studentList;


    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_student, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        Student student = studentList.get(position);

        holder.tvStudentName.setText(student.name);
        holder.tvDepartment.setText("Department  :  " + student.Department);
        holder.tvPhone.setText("Phone  :  " + student.PhoneNumber);
        holder.tvEmail.setText("Email  :  " + student.Email);
//        holder.tvStudentId.setText("ID  :  " + student._id);

        String qrData =
                "Name: " + student.name + "\n" +
                        "Department: " + student.Department + "\n" +
                        "Phone: " + student.PhoneNumber + "\n" +
                        "Email: " + student.Email;

        Bitmap qrBitmap = generateQR(qrData);

        holder.imgQR.setImageBitmap(qrBitmap);
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvStudentName, tvDepartment, tvStudentId,tvPhone,tvEmail;
        ImageView imgQR;

        public ViewHolder(View itemView) {
            super(itemView);

            tvStudentName = itemView.findViewById(R.id.tvStudentName);
            tvDepartment = itemView.findViewById(R.id.tvDepartment);
            tvPhone = itemView.findViewById(R.id.tvPhone);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            tvStudentId = itemView.findViewById(R.id.tvStudentId);
            imgQR = itemView.findViewById(R.id.imgQR);
        }
    }
}