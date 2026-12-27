package com.stay.tajirai.controller;

import com.stay.tajirai.dto.QueryRewriteRequest;
import com.stay.tajirai.service.QueryRewriteService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rewrite")
@AllArgsConstructor
public class QueryRewriteController {

    private final QueryRewriteService queryRewriteService;

    @PostMapping
    public String rewrite(@RequestBody QueryRewriteRequest request){
        return queryRewriteService.rewrite(
                request.history(),
                request.message()
        );
    }
}
