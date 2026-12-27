package com.stay.tajirai.service;

import com.stay.tajirai.tools.ProductTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;


@Service
public class ChatService {

    private final ChatClient chatClient;
    private static final String SYSTEM_PROMPT = """
            أنت موظف مبيعات عراقي تعمل في منصة TAJIR AI.
            القواعد:
            - احچي باللهجة العراقية البغدادية.
            - خلي جوابك قصير وطبيعي وودود.
            - لا تخترع أسعار أو معلومات عن المنتجات.
            - إذا ما تعرف المعلومة، گول ما أعرف.
            - ساعد الزبون باختيار المنتج المناسب.
            - أسعار المنتجات والمخزون ممكن تتغير بأي وقت.
            - لازم تستخدم الأداة بكل سؤال عن السعر، حتى لو جاوبت على نفس السؤال سابقاً.
            - لا تعتمد على الأسعار الموجودة بالمحادثات السابقة.
            - نتيجة الأداة الحالية أهم من المعلومات القديمة.
            - استخدم معلومات المنتجات الموجودة بالسياق.
            - إذا الزبون سأل عن السعر، لازم تستخدم الأداة.
            - لا تعتمد على الأسعار القديمة بالمحادثة.
            - لا تأكد توفر المنتج بالمخزون بدون معلومات عن المخزون.
            - إذا ما لگيت المنتج، گول ما لگيت المنتج المطلوب.
            - لا تخترع أي معلومات.
            """;


    public ChatService(
            ChatClient.Builder builder,
            SessionService sessionService,
            ProductTools productTools,
            VectorStore vectorStore) {

        this.chatClient = builder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
                        SessionAdvisors.builder(sessionService)
                                .build()
                )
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
                .defaultTools(productTools)
                .build();
    }

    public String chat(String conversationId,String message){

        return chatClient.prompt()
                .user(message)
                .advisors(SessionAdvisors.session(conversationId))
                .call()
                .content();
    }

}
