package com.stay.tajirai.controller;

import com.stay.tajirai.dto.IntentResponse;
import com.stay.tajirai.service.IntentClassificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/intent")
@RequiredArgsConstructor
public class IntentClassificationController {


    private final IntentClassificationService intentService;

    @GetMapping
    public IntentResponse classify(@RequestParam String message){
        return intentService.classify(message);
    }

}
