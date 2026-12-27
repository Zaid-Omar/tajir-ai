package com.stay.tajirai.service;

import lombok.AllArgsConstructor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class EmbeddingService {

    private final EmbeddingModel embeddingModel;

    public float[] embed(String text){
        return embeddingModel.embed(text);
    }

    public double similarity(String text1, String text2){
        float[] a = embed(text1);
        float[] b = embed(text2);

        double dotProduct = 0;
        double normA = 0;
        double normB = 0;

        for (int i = 0; i < a.length; i++) {
            dotProduct+=(double) a[i] * b[i];
            normA += (double) a[i] * a[i];
            normB += (double) b[i] * b[i];
        }

        return dotProduct/
                (Math.sqrt(normA) * Math.sqrt(normB));
    }

}
