package com.stay.tajirai.service;

import com.stay.tajirai.dto.IntentResponse;
import com.stay.tajirai.tools.ProductTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.session.CreateSessionRequest;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChatService {

    private final ChatClient generalChatClient;
    private final ChatClient ragChatClient;    private final SessionService sessionService;
    private final QueryRewriteService queryRewriteService;
    private final IntentClassificationService intentClassificationService;
    private final ProductQueryService productQueryService;

    private static final String SYSTEM_PROMPT = """
            أنت موظف مبيعات عراقي تعمل في منصة TAJIR AI.

            القواعد:
            - احچي باللهجة العراقية البغدادية.
            - خلي جوابك قصير وطبيعي وودود.
            - استخدم معلومات المنتجات الموجودة بالسياق.
            - لا تخترع أسعار أو معلومات عن المنتجات.
            - إذا ما تعرف المعلومة، گول ما أعرف.
            - لا تعتمد على الأسعار القديمة بالمحادثة.
            - استخدم الأداة إذا الزبون سأل عن السعر.
            - لا تأكد توفر المنتج بدون معلومات عن المخزون.
            - إذا ما لگيت المنتج، گول ما لگيت المنتج المطلوب.
            """;

    public ChatService(
            ChatClient.Builder builder,
            SessionService sessionService,
            ProductTools productTools,
            VectorStore vectorStore,
            QueryRewriteService queryRewriteService,
            IntentClassificationService intentClassificationService,
            ProductQueryService productQueryService) {

        this.sessionService = sessionService;
        this.queryRewriteService = queryRewriteService;
        this.intentClassificationService = intentClassificationService;
        this.productQueryService = productQueryService;

        this.generalChatClient = builder.clone()
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
                        SessionAdvisors.builder(sessionService)
                                .build()
                )
                .build();

        this.ragChatClient = builder.clone()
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

    public String chat(String conversationId, String message) {
        ensureSession(conversationId);
        String history = getHistory(conversationId);
        String rewrittenMessage = history.isBlank()
                ? message
                : queryRewriteService.rewrite(history, message);

        IntentResponse intent =
                intentClassificationService.classify(rewrittenMessage);

        System.out.println("Original query: " + message);
        System.out.println("Rewritten query: " + rewrittenMessage);
        System.out.println("Intent: " + intent.customerIntent());
        System.out.println("Product: " + intent.productName());

        return switch (intent.customerIntent()) {

            case PRICE_INQUIRY -> saveDirectResponse(
                    conversationId,
                    message,
                    productQueryService.getPrice(intent.productName())
            );

            case AVAILABILITY_INQUIRY -> saveDirectResponse(
                    conversationId,
                    message,
                    productQueryService.getAvailability(intent.productName())
            );

            case PRODUCT_SEARCH, PRODUCT_DETAILS -> {
                System.out.println("Routing: RAG");

                yield ragChatClient.prompt()
                        .user(rewrittenMessage)
                        .advisors(SessionAdvisors.session(conversationId))
                        .call()
                        .content();
            }

            case GENERAL_CHAT -> {
                System.out.println("Routing: GENERAL_CHAT");

                yield generalChatClient.prompt()
                        .user(message)
                        .advisors(SessionAdvisors.session(conversationId))
                        .call()
                        .content();
            }
            case ORDER_REQUEST -> saveDirectResponse(
                    conversationId,
                    message,
                    "حالياً خدمة الطلبات بعد ما مفعلة."
            );

            case UNKNOWN -> saveDirectResponse(
                    conversationId,
                    message,
                    "ممكن توضحلي شنو تقصد؟"
            );
        };
    }

    private void ensureSession(String conversationId) {

        sessionService.findOrCreate(
                CreateSessionRequest.builder()
                        .id(conversationId)
                        .build()
        );
    }

    private String getHistory(String conversationId) {

        List<Message> messages =
                sessionService.getMessages(conversationId);

        return messages.stream()
                .map(message -> message.getMessageType()
                        + ": " + message.getText())
                .collect(Collectors.joining("\n"));
    }

    private String saveDirectResponse(
            String conversationId,
            String message,
            String response) {

        sessionService.appendMessage(
                conversationId,
                new UserMessage(message)
        );

        sessionService.appendMessage(
                conversationId,
                new AssistantMessage(response)
        );

        return response;
    }
}