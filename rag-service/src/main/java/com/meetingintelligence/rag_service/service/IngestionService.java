package com.meetingintelligence.rag_service.service;

import com.meetingintelligence.rag_service.event.AnalysisRequestedEvent;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class IngestionService {

    private final VectorStore vectorStore;
    private final TokenTextSplitter splitter = TokenTextSplitter.builder()
            .withChunkSize(200)
            .build();

    public IngestionService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public int save(AnalysisRequestedEvent event) {
        // remove old chunks, so there are no duplicates
        vectorStore.delete("meetingId == " + event.meetingId());

        Map<String, Object> details = Map.of(
                "meetingId", event.meetingId(),
                "ownerEmail", event.ownerEmail(),
                "title", Objects.toString(event.title(), ""));

        Document transcript = new Document(event.transcript(), details);
        List<Document> chunks = splitter.apply(List.of(transcript));

        vectorStore.add(chunks);   // makes embeddings and saves them
        return chunks.size();
    }
    public void delete(Long meetingId) {
        vectorStore.delete("meetingId == " + meetingId);
    }
}