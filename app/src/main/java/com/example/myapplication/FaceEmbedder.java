package com.example.myapplication;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.graphics.Bitmap;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import org.tensorflow.lite.Interpreter;

public class FaceEmbedder {
    private Interpreter interpreter;
    private static final int INPUT_SIZE = 112; // MobileFaceNet standard
    private static final int EMBEDDING_SIZE = 192;
    private static final String MODEL_FILE = "mobile_face_net.tflite";

    public FaceEmbedder(Context context) throws IOException {
        interpreter = new Interpreter(loadModelFile(context, MODEL_FILE));
    }

    private ByteBuffer loadModelFile(Context context, String modelName) throws IOException {
        AssetFileDescriptor fileDescriptor = context.getAssets().openFd(modelName);
        FileInputStream inputStream = new FileInputStream(fileDescriptor.getFileDescriptor());
        FileChannel fileChannel = inputStream.getChannel();
        long startOffset = fileDescriptor.getStartOffset();
        long declaredLength = fileDescriptor.getDeclaredLength();
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
    }

    public float[] getFaceEmbedding(Bitmap bitmap) {
        // 1. Resize to model input
        Bitmap resized = Bitmap.createScaledBitmap(bitmap, INPUT_SIZE, INPUT_SIZE, true);
        
        // 2. Preprocess to ByteBuffer
        ByteBuffer inputBuffer = convertBitmapToByteBuffer(resized);
        
        // 3. Run Inference
        float[][] output = new float[1][EMBEDDING_SIZE];
        interpreter.run(inputBuffer, output);
        
        return output[0]; // Return the 128-float vector
    }

    private ByteBuffer convertBitmapToByteBuffer(Bitmap bitmap) {
        ByteBuffer byteBuffer = ByteBuffer.allocateDirect(4 * 1 * INPUT_SIZE * INPUT_SIZE * 3);
        byteBuffer.order(ByteOrder.nativeOrder());
        int[] intValues = new int[INPUT_SIZE * INPUT_SIZE];
        bitmap.getPixels(intValues, 0, bitmap.getWidth(), 0, 0, bitmap.getWidth(), bitmap.getHeight());
        
        int pixel = 0;
        // Normalize: (val - 128) / 128.0f to get -1 to 1 range
        for (int i = 0; i < INPUT_SIZE; ++i) {
            for (int j = 0; j < INPUT_SIZE; ++j) {
                int val = intValues[pixel++];
                byteBuffer.putFloat((((val >> 16) & 0xFF) - 128) / 128.0f); // R
                byteBuffer.putFloat((((val >> 8) & 0xFF) - 128) / 128.0f);  // G
                byteBuffer.putFloat(((val & 0xFF) - 128) / 128.0f);         // B
            }
        }
        return byteBuffer;
    }
}