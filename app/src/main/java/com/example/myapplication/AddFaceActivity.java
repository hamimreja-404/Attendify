package com.example.myapplication;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.*;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.face.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddFaceActivity extends AppCompatActivity {
    private PreviewView previewView;
    private EnrollmentOverlay enrollmentOverlay; // New Overlay
    private FaceDetector detector;
    private FaceEmbedder faceEmbedder;
    private EmbeddingStore embeddingStore;
    private ExecutorService cameraExecutor;
    private boolean isCapturing = false;
    private int captureCount = 0;
    private final int MAX_CAPTURES = 5; // You can increase this to 10 if you want
    private List<float[]> collectedEmbeddings = new ArrayList<>();
    private TextView statusText;
    private EditText nameInput;
    private Button btnStart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_face);

        // Hide Keyboard when touching outside
        findViewById(R.id.rootLayout).setOnClickListener(v -> hideKeyboard());

        previewView = findViewById(R.id.previewView);
        enrollmentOverlay = findViewById(R.id.enrollmentOverlay);
        statusText = findViewById(R.id.statusText);
        nameInput = findViewById(R.id.nameInput);
        btnStart = findViewById(R.id.btnStartEnroll);

        cameraExecutor = Executors.newSingleThreadExecutor();
        embeddingStore = new EmbeddingStore(this);

        try { faceEmbedder = new FaceEmbedder(this); } catch (Exception e) {}

        FaceDetectorOptions options = new FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                .setContourMode(FaceDetectorOptions.CONTOUR_MODE_NONE)
                .build();
        detector = FaceDetection.getClient(options);

        startCamera();

        btnStart.setOnClickListener(v -> {
            String name = nameInput.getText().toString();
            if(name.isEmpty()) {
                Toast.makeText(this, "Enter Name first", Toast.LENGTH_SHORT).show();
                return;
            }
            hideKeyboard(); // Close keyboard on start
            isCapturing = true;
            captureCount = 0;
            collectedEmbeddings.clear();
            statusText.setText("Look straight ahead...");
            enrollmentOverlay.setProgress(0, MAX_CAPTURES);
            btnStart.setEnabled(false); // Disable button while scanning
        });
    }

    private void hideKeyboard() {
        View view = this.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(this);
        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());
                ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();
                imageAnalysis.setAnalyzer(cameraExecutor, imageProxy -> processImage(imageProxy));
                CameraSelector cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA;
                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalysis);
            } catch (Exception e) {}
        }, ContextCompat.getMainExecutor(this));
    }

    @androidx.annotation.OptIn(markerClass = ExperimentalGetImage.class)
    private void processImage(ImageProxy imageProxy) {
        InputImage image = InputImage.fromMediaImage(imageProxy.getImage(), 
                imageProxy.getImageInfo().getRotationDegrees());

        detector.process(image)
            .addOnSuccessListener(faces -> {
                boolean hasFace = !faces.isEmpty();
                
                // Update Overlay Colors (Red/Green)
                runOnUiThread(() -> enrollmentOverlay.setFaceDetected(hasFace));

                if (hasFace && isCapturing && captureCount < MAX_CAPTURES) {
                    Face face = faces.get(0); 
                    Bitmap frame = ImageUtils.toBitmap(imageProxy);
                    frame = ImageUtils.rotateBitmap(frame, imageProxy.getImageInfo().getRotationDegrees());
                    Bitmap faceBitmap = ImageUtils.cropFace(frame, face.getBoundingBox());
                    
                    if (faceBitmap != null && faceEmbedder != null) {
                        float[] embedding = faceEmbedder.getFaceEmbedding(faceBitmap);
                        collectedEmbeddings.add(embedding);
                        captureCount++;
                        
                        // Update UI
                        final int current = captureCount;
                        runOnUiThread(() -> {
                            enrollmentOverlay.setProgress(current, MAX_CAPTURES);
                            
                            // Angle Instructions
                            if(current == 1) statusText.setText("Turn head slightly LEFT");
                            else if(current == 2) statusText.setText("Turn head slightly RIGHT");
                            else if(current == 3) statusText.setText("Tilt head UP slightly");
                            else if(current == 4) statusText.setText("Tilt head DOWN slightly");
                            else statusText.setText("Processing...");
                        });

                        // Small delay to let user move head
                        try { Thread.sleep(500); } catch (InterruptedException e) {}

                        if (captureCount == MAX_CAPTURES) {
                            finalizeEnrollment();
                        }
                    }
                }
            })
            .addOnCompleteListener(task -> imageProxy.close());
    }

    private void finalizeEnrollment() {
        isCapturing = false;
        // Average the embeddings (192 size for your model)
        float[] avgEmbedding = new float[192];
        for(float[] vector : collectedEmbeddings) {
            for(int i=0; i<192; i++) avgEmbedding[i] += vector[i];
        }
        for(int i=0; i<192; i++) avgEmbedding[i] /= (float)MAX_CAPTURES;

        String name = nameInput.getText().toString();
        embeddingStore.addFace(name, avgEmbedding);
        
        runOnUiThread(() -> {
            statusText.setText("Enrollment Complete!");
            Toast.makeText(this, name + " Saved Successfully!", Toast.LENGTH_LONG).show();
            btnStart.setEnabled(true);
            finish();
        });
    }
}