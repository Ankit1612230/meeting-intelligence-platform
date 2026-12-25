package com.meetingintelligence.rag_service.event;

public record AnalysisRequestedEvent(
        Long meetingId,
        String ownerEmail,
        String title,
        String meetingDate,
        String transcript) {
}