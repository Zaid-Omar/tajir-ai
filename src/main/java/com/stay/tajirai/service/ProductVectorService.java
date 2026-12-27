package com.stay.tajirai.service;

import com.stay.tajirai.entity.Product;
import com.stay.tajirai.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProductVectorService {

    private final VectorStore vectorStore;
    private final ProductRepository productRepository;


    public void indexProducts(){
        List<Product> products = productRepository.findAll();
        List<Document> documents = products.stream()
                .map(this::toDocument)
                .toList();

        System.out.println("Documents created: " + documents.size());

        if (documents.isEmpty()){
            throw new IllegalStateException("No Products found");
        }

        vectorStore.add(documents);
        System.out.println("Documents saved successfully");

    }

    private Document toDocument(Product product) {

        String content= """
                Product: %s
                Description: %s
                Color: %s
                Size: %s
                """.formatted(
                product.getName(),
                product.getDescription(),
                product.getColor(),
                product.getSize()
        );

        return new Document(content, Map.of("productId",product.getId()));
    }

    public List<Document> search(String query){
        return vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(query)
                        .topK(3)
                        .similarityThreshold(0.0)
                        .build()
        );

    }

}
