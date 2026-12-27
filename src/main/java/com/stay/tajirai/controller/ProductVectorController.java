package com.stay.tajirai.controller;

import com.stay.tajirai.service.ProductVectorService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vectors")
@RequiredArgsConstructor
public class ProductVectorController {


    private final ProductVectorService productVectorService;

    @PostMapping("/index")
    public String indexProducts(){
        productVectorService.indexProducts();
        return "Products indexed successfully";
    }

    @GetMapping("/search")
    public List<Document> search(@RequestParam String query){
        return productVectorService.search(query);
    }

}
