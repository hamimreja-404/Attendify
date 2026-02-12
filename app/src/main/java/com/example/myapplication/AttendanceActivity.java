package com.example.myapplication;

import android.graphics.Bitmap;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.OptIn;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.*;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.face.*;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AttendanceActivity extends AppCompatActivity {
    private PreviewView previewView;
    private FaceBoxOverlay faceOverlay;
    private TextView resultText;
    private FaceDetector detector;
    private FaceEmbedder faceEmbedder;
    private EmbeddingStore embeddingStore;
    private AttendanceStorage attendanceStorage; // Storage for logs
    private ExecutorService cameraExecutor;
    private static final float MATCH_THRESHOLD = 0.65f;

    // STABILITY VARIABLES
    private String lastRecognizedName = "";
    private boolean isFacePresent = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance);

        previewView = findViewById(R.id.previewView);
        faceOverlay = findViewById(R.id.faceOverlay);
        resultText = findViewById(R.id.resultText);

        cameraExecutor = Executors.newSingleThreadExecutor();
        embeddingStore = new EmbeddingStore(this);
        attendanceStorage = new AttendanceStorage(this); // Init storage

        try {
            faceEmbedder = new FaceEmbedder(this);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Model Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }

        FaceDetectorOptions options = new FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                .build();
        detector = FaceDetection.getClient(options);

        startCamera();
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> future = ProcessCameraProvider.getInstance(this);
        future.addListener(() -> {
            try {
                ProcessCameraProvider provider = future.get();
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                ImageAnalysis analysis = new ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();
                analysis.setAnalyzer(cameraExecutor, this::processImage);

                provider.unbindAll();
                provider.bindToLifecycle(this, CameraSelector.DEFAULT_FRONT_CAMERA, preview, analysis);
            } catch (Exception e) {}
        }, ContextCompat.getMainExecutor(this));
    }

    @OptIn(markerClass = ExperimentalGetImage.class)
    private void processImage(ImageProxy imageProxy) {
        InputImage image = InputImage.fromMediaImage(imageProxy.getImage(),
                imageProxy.getImageInfo().getRotationDegrees());

        detector.process(image)
                .addOnSuccessListener(faces -> {
                    if (!faces.isEmpty()) {
                        isFacePresent = true;
                        Face face = faces.get(0);

                        float scaleX = (float) previewView.getWidth() / image.getWidth();
                        float scaleY = (float) previewView.getHeight() / image.getHeight();

                        if (imageProxy.getImageInfo().getRotationDegrees() == 90 || imageProxy.getImageInfo().getRotationDegrees() == 270) {
                            scaleX = (float) previewView.getWidth() / image.getHeight();
                            scaleY = (float) previewView.getHeight() / image.getWidth();
                        }

                        Rect box = face.getBoundingBox();
                        RectF scaledRect = new RectF(
                                box.left * scaleX,
                                box.top * scaleY,
                                box.right * scaleX,
                                box.bottom * scaleY
                        );

                        float centerX = previewView.getWidth() / 2f;
                        float diff = centerX - scaledRect.centerX();
                        scaledRect.left = centerX + diff - (scaledRect.width()/2);
                        scaledRect.right = centerX + diff + (scaledRect.width()/2);

                        Bitmap frame = ImageUtils.toBitmap(imageProxy);
                        frame = ImageUtils.rotateBitmap(frame, imageProxy.getImageInfo().getRotationDegrees());
                        Bitmap faceBitmap = ImageUtils.cropFace(frame, face.getBoundingBox());

                        if (faceBitmap != null && faceEmbedder != null) {
                            float[] currentEmbedding = faceEmbedder.getFaceEmbedding(faceBitmap);
                            identifyFace(currentEmbedding, scaledRect);
                        }
                    } else {
                        if(isFacePresent) {
                            isFacePresent = false;
                            lastRecognizedName = "";
                            runOnUiThread(() -> {
                                resultText.setText("Scanning...");
                                faceOverlay.reset();
                            });
                        }
                    }
                })
                .addOnCompleteListener(task -> imageProxy.close());
    }

    private void identifyFace(float[] currentEmbedding, RectF faceRect) {
        Map<String, float[]> registered = embeddingStore.getAllEmbeddings();
        String bestMatchName = "Unknown";
        float maxSimilarity = -1.0f;

        for (Map.Entry<String, float[]> entry : registered.entrySet()) {
            // Using your local Utils class here automatically
            float similarity = Utils.cosineSimilarity(currentEmbedding, entry.getValue());
            if (similarity > maxSimilarity) {
                maxSimilarity = similarity;
                bestMatchName = entry.getKey();
            }
        }

        if (maxSimilarity < MATCH_THRESHOLD) {
            bestMatchName = "Unknown";
        }

        final String finalName = bestMatchName;

        if (finalName.equals(lastRecognizedName)) {
            runOnUiThread(() -> faceOverlay.setFace(faceRect, finalName));
            return;
        }

        lastRecognizedName = finalName;

        // Log the attendance if it's a real person
        if (!finalName.equals("Unknown")) {
            attendanceStorage.logAttendance(finalName);
        }

        runOnUiThread(() -> {
            if (!finalName.equals("Unknown")) {
                resultText.setText("Verified: " + finalName);
                faceOverlay.setFace(faceRect, finalName);
                faceOverlay.showSuccessTick();
            } else {
                resultText.setText("Unknown User");
                faceOverlay.setFace(faceRect, "Unknown");
            }
        });
    }
}