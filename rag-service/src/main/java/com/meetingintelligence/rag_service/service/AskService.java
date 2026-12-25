package com.meetingintelligence.rag_service.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AskService {

    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    public AskService(VectorStore vectorStore, ChatClient.Builder builder) {
        this.vectorStore = vectorStore;
        this.chatClient = builder.build();
    }

    public String ask(String question,Long meetingId, String email) {
        var f = new FilterExpressionBuilder();
        var filter = f.and(f.eq("ownerEmail", email), f.eq("meetingId", meetingId)).build();
        List<Document> chunks = vectorStore.similaritySearch(SearchRequest.builder()
                .query(question)
                .topK(4)
                .filterExpression(filter)
                .build());

        if (chunks.isEmpty()) {
            return "I found nothing in your meetings.";
        }

        String context = chunks.stream()
                .map(c -> "Meeting: " + c.getMetadata().get("title") + "\n" + c.getText())
                .collect(Collectors.joining("\n\n"));

        return chatClient.prompt()
                .system("Answer only from the meeting text. If the answer is not there, say you don't know.")
                .user("Meeting text:\n" + context + "\n\nQuestion: " + question)
                .call()
                .content();
    }
}