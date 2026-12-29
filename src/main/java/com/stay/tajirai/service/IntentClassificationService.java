package com.stay.tajirai.service;


import com.stay.tajirai.dto.IntentResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class IntentClassificationService {

    private final ChatClient chatClient;

    public IntentClassificationService(ChatClient.Builder builder){
        this.chatClient=builder.build();
    }

    public IntentResponse classify(String message){

        return chatClient.prompt()
                .system(
                        """
        Classify the customer message into exactly one intent.

        Available intents:

        PRICE_INQUIRY:
        Customer asks about a product price.

        AVAILABILITY_INQUIRY:
        Customer asks whether a product is available.

        PRODUCT_DETAILS:
        Customer asks about size, color, material
        or other product characteristics.

        PRODUCT_SEARCH:
        Customer is looking for a product
        without explicitly requesting a purchase.

        ORDER_REQUEST:
        Customer explicitly wants to buy or order
        a product.

        GENERAL_CHAT:
        Greetings, personal questions or casual conversation.

        UNKNOWN:
        The customer's intent cannot be determined.

        Examples:
        "دا ادور على قميص أبيض" -> PRODUCT_SEARCH
        "اريد اشتري قميص أبيض" -> ORDER_REQUEST
        "عندكم قميص أبيض؟" -> AVAILABILITY_INQUIRY
        "شكد سعره؟" -> PRICE_INQUIRY

        Extract the product name in English.
        Use null if no product is mentioned.
        Do not invent missing product information.
        Do not answer the customer.
        """
                )
                .user(message)
                .call()
                .entity(IntentResponse.class);
    }

}

