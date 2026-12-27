package com.stay.tajirai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

@Service
public class RagAdvisorService {

    private final ChatClient chatClient;

    public RagAdvisorService(ChatClient.Builder builder, VectorStore vectorStore){
        this.chatClient= builder
                .defaultSystem("""
                        أنت موظف مبيعات عراقي في TAJIR AI.
                        احچي باللهجة العراقية البغدادية.
                        خلي جوابك قصير وطبيعي.
                        لا تخترع أسعار أو معلومات.
                        لا تأكد توفر المنتج بالمخزون
                        بدون معلومات عن المخزون.
                        """)
                .defaultAdvisors(
                        QuestionAnswerAdvisor.builder(vectorStore)
                                .searchRequest(
                                        SearchRequest.builder()
                                                .topK(3)
                                                .similarityThreshold(0.45)
                                                .build()
                                )
                                .build()
                )
                .build();
    }

    public String chat(String message){
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }

}
