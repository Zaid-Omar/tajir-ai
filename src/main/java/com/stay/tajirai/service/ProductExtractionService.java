package com.stay.tajirai.service;

import com.stay.tajirai.dto.ProductRequest;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ProductExtractionService {

    private final ChatClient chatClient;

    public ProductExtractionService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public ProductRequest extract(String message){
        return chatClient.prompt()
                .system("""
                          Extract product information from the
                          customer message.
                          Translate product and color into English.
                          Do not invent missing information.
                          Use null for unknown values.
                        """)
                .user(message)
                .call()
                .entity(ProductRequest.class);
    }
}
