package com.example.myapplication;

public class Utils {
    // Cosine Similarity: 1.0 = exact match, -1.0 = opposite
    public static float cosineSimilarity(float[] vectorA, float[] vectorB) {
        float dotProduct = 0.0f;
        float normA = 0.0f;
        float normB = 0.0f;
        for (int i = 0; i < vectorA.length; i++) {
            dotProduct += vectorA[i] * vectorB[i];
            normA += vectorA[i] * vectorA[i];
            normB += vectorB[i] * vectorB[i];
        }
        return dotProduct / ((float) (Math.sqrt(normA) * Math.sqrt(normB)));
    }
}