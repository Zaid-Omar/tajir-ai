package com.stay.tajirai.controller;

import com.stay.tajirai.service.RagAdvisorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rag/advisor")
@RequiredArgsConstructor
public class RagAdvisorController {

    private final RagAdvisorService ragAdvisorService;

    @GetMapping
    public String chat(@RequestParam String message){
        return ragAdvisorService.chat(message);
    }

}
