package com.stay.tajirai.controller;

import com.stay.tajirai.service.RagService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rag")
@RequiredArgsConstructor
public class RaqController {

    private final RagService ragService;

    @GetMapping
    public String chat(@RequestParam String message){
        return ragService.chat(message);
    }


}
