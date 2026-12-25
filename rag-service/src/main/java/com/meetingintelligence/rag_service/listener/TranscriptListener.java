package com.meetingintelligence.rag_service.listener;

import com.meetingintelligence.rag_service.event.AnalysisRequestedEvent;
import com.meetingintelligence.rag_service.service.IngestionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TranscriptListener {

    private static final Logger log = LoggerFactory.getLogger(TranscriptListener.class);

    private final IngestionService ingestionService;

    public TranscriptListener(IngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    @KafkaListener(topics = "analysis.requested")
    void onTranscript(AnalysisRequestedEvent event) {
        int count = ingestionService.save(event);
        log.info("Saved {} chunks for meeting {}", count, event.meetingId());
    }
    @KafkaListener(topics = "meeting.deleted",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    void onDeleted(String meetingId) {
        ingestionService.delete(Long.valueOf(meetingId));
        log.info("Deleted chunks of meeting {}", meetingId);
    }
}