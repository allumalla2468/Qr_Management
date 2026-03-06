package com.example.qr_management.activies;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.OptIn;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.*;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.qr_management.R;
import com.example.qr_management.api.ApiService;
import com.example.qr_management.api.RetrofitClient;
import com.example.qr_management.model.*;
import com.google.android.material.button.MaterialButton;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.barcode.*;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.*;

public class QRScannerActivity extends AppCompatActivity {

    PreviewView previewView;
    TextView tvResult;
    MaterialButton btnIssue, btnReturn;

    ExecutorService cameraExecutor;

    String scannedBookId = "";
    String studentId;
    private static final int CAMERA_PERMISSION_CODE = 100;


    ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qrscanner);

        previewView = findViewById(R.id.previewView);
        tvResult = findViewById(R.id.tvResult);
        btnIssue = findViewById(R.id.btnIssue);
        btnReturn = findViewById(R.id.btnReturn);

        apiService = RetrofitClient.getClient().create(ApiService.class);

        studentId = getSharedPreferences("library", MODE_PRIVATE)
                .getString("user_id", "");

        Log.d("QR_INIT","StudentId = "+studentId);

        cameraExecutor = Executors.newSingleThreadExecutor();

        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {

            startCamera();

        } else {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_PERMISSION_CODE);
        }

        btnIssue.setOnClickListener(v -> issueBook());
        btnReturn.setOnClickListener(v -> returnBook());
    }

    // ================= CAMERA =================

    private void startCamera() {

        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {

            try {

                ProcessCameraProvider cameraProvider =
                        cameraProviderFuture.get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                ImageAnalysis imageAnalysis =
                        new ImageAnalysis.Builder()
                                .setBackpressureStrategy(
                                        ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build();

                imageAnalysis.setAnalyzer(cameraExecutor,
                        this::processImageProxy);

                CameraSelector cameraSelector =
                        CameraSelector.DEFAULT_BACK_CAMERA;

                cameraProvider.unbindAll();

                cameraProvider.bindToLifecycle(
                        this,
                        cameraSelector,
                        preview,
                        imageAnalysis);

            } catch (Exception e) {
                Log.e("CAMERA","Error "+e.getMessage());
            }

        }, ContextCompat.getMainExecutor(this));
    }

    // ================= QR PROCESS =================

    @OptIn(markerClass = ExperimentalGetImage.class)
    private void processImageProxy(ImageProxy imageProxy) {

        if(imageProxy.getImage()==null){
            imageProxy.close();
            return;
        }

        InputImage image =
                InputImage.fromMediaImage(
                        imageProxy.getImage(),
                        imageProxy.getImageInfo().getRotationDegrees());

        BarcodeScanner scanner =
                BarcodeScanning.getClient();

        scanner.process(image)
                .addOnSuccessListener(barcodes -> {

                    for(Barcode barcode : barcodes){

                        String result = barcode.getRawValue();

                        if(result!=null){

                            Log.d("QR_SCAN","RAW = "+result);

                            runOnUiThread(() -> {
                                tvResult.setText(result);
                            });

                            onQrScanned(result);
                        }
                    }

                    imageProxy.close();
                })
                .addOnFailureListener(e -> {
                    Log.e("QR_SCAN","Fail "+e.getMessage());
                    imageProxy.close();
                });
    }

    // ================= PARSE QR =================

    private void onQrScanned(String qrText){

        try{

            String[] lines = qrText.split("\n");

            for(String line : lines){

                if(line.startsWith("BookId:")){
                    scannedBookId =
                            line.replace("BookId:","").trim();

                    Log.d("QR_SCAN",
                            "BOOK ID = "+scannedBookId);
                }
            }

        }catch(Exception e){
            Log.e("QR_PARSE","Error");
        }
    }

    // ================= ISSUE =================

    private void issueBook(){

        Log.d("ISSUE","Clicked");
        Log.d("ISSUE","BookId="+scannedBookId);

        if(scannedBookId.isEmpty()){
            Toast.makeText(this,"Scan book first",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String date = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()).format(new Date());

        IssueBookRequest request = new IssueBookRequest();
        request.bookId = scannedBookId;
        request.studentId = studentId;
        request.issueDate = date;

        apiService.issueBook(request).enqueue(new Callback<IssueResponse>() {

            @Override
            public void onResponse(Call<IssueResponse> call,
                                   Response<IssueResponse> response) {

                Log.d("ISSUE","API CODE = " + response.code());

                if(response.isSuccessful() && response.body()!=null){

                    Toast.makeText(QRScannerActivity.this,
                            response.body().message,
                            Toast.LENGTH_LONG).show();

                } else {

                    try {
                        String error =
                                response.errorBody().string();

                        Log.e("ISSUE_ERROR", error);

                        Toast.makeText(QRScannerActivity.this,
                                "This book is already issued to the student " ,
                                Toast.LENGTH_LONG).show();

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onFailure(Call<IssueResponse> call, Throwable t) {

                Log.e("ISSUE","ERROR "+t.getMessage());
            }
        });
    }

    // ================= RETURN =================

    private void returnBook(){

        Log.d("RETURN","Clicked");

        if(scannedBookId.isEmpty()){
            Toast.makeText(this,"Scan book first",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String date = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()).format(new Date());

        ReturnBookRequest request = new ReturnBookRequest();
        request.bookId = scannedBookId;
        request.studentId = studentId;
        request.returnDate = date;

        apiService.returnBook(request).enqueue(new Callback<ReturnResponse>() {

            @Override
            public void onResponse(Call<ReturnResponse> call,
                                   Response<ReturnResponse> response) {

                Log.d("RETURN","API CODE = " + response.code());

                if(response.isSuccessful() && response.body()!=null){

                    Toast.makeText(QRScannerActivity.this,
                            response.body().message,
                            Toast.LENGTH_LONG).show();

                } else {

                    try {
                        String error =
                                response.errorBody().string();

                        Log.e("RETURN_ERROR", error);

                        Toast.makeText(QRScannerActivity.this,
                                "No active issue record found",
                                Toast.LENGTH_LONG).show();

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onFailure(Call<ReturnResponse> call, Throwable t) {

                Log.e("RETURN","ERROR "+t.getMessage());
            }
        });
    }
}