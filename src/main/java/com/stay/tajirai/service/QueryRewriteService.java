package com.stay.tajirai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class QueryRewriteService {


    private final ChatClient chatClient;

    public QueryRewriteService(ChatClient.Builder builder){
        this.chatClient= builder.build();
    }

    public String rewrite(String history,String message){
        return chatClient.prompt()
                .system("""
                        You are a query rewriting assistant.

                        Rewrite the latest customer message
                        into a standalone query using the
                        conversation history.

                        Resolve references to products.
                        Preserve the original intent.
                        Do not answer the question.
                        Do not invent information.
                        Return only the rewritten query.
                        Keep the original language.
                        """
                ).user("""
                        Conversation history:
                        %s

                        Latest message:
                        %s
                        """.formatted(history, message))
                .call()
                .content();
    }

}
