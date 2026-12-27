package com.stay.tajirai.tools;

import com.stay.tajirai.dto.ProductPriceResponse;
import com.stay.tajirai.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
@RequiredArgsConstructor
public class ProductTools {

    private final ProductRepository productRepository;

    @Tool(description = """
            Look up the current product price.
            Always use this tool for product price questions.
            If found is false, the product was not found.
            Never invent a price.
            """)
    public ProductPriceResponse getProductPrice(
            @ToolParam(description = "Product name in english") String productName
    ){
        System.out.println("Tool calling: "+ productName);

        return productRepository
                .findFirstByNameIgnoreCase(productName.trim())
                .map(product -> new ProductPriceResponse(
                        true,
                        product.getName(),
                        product.getPrice(),
                        "IQD"
                ))
                .orElseGet(() -> new ProductPriceResponse(
                        false,
                        productName,
                        null,
                        "IQD"
                ));

    }

}
