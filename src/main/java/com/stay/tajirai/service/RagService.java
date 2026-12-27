package com.stay.tajirai.service;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RagService {
    private final ChatClient chatClient;
    private final ProductVectorService productVectorService;

    public RagService(ChatClient.Builder builder,ProductVectorService productVectorService){
        this.chatClient= builder.build();
        this.productVectorService=productVectorService;
    }

    public String chat(String message){
        List<Document> documents = productVectorService.search(message);

        String context= documents.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));


        return chatClient.prompt()
                .system(
                        """
                         أنت موظف مبيعات عراقي.
                         جاوب باللهجة العراقية.
                         استخدم معلومات المنتجات الموجودة أدناه فقط.
                         لا تخترع أسعار أو منتجات.
                         إذا المنتج المطلوب مو موجود بالمعلومات،
                         گول للزبون ما لگيت المنتج المطلوب.
 
                         Product information:
                         %s
                         """.formatted(context))
                .user(message)
                .call()
                .content();
    }
}
