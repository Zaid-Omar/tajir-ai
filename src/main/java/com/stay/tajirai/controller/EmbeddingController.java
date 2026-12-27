package com.stay.tajirai.controller;

import com.stay.tajirai.service.EmbeddingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/embeddings")
@RequiredArgsConstructor
public class EmbeddingController {

    private final EmbeddingService embeddingService;

    @GetMapping
    public float[] embed(@RequestParam String text){
        return embeddingService.embed(text);
    }
    @GetMapping("/similarity")
    public double similarity(
            @RequestParam String text1,
            @RequestParam String text2
    ){
        return embeddingService.similarity(text1,text2);
    }
}
