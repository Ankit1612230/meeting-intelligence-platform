package com.meetingintelligence.rag_service.controller;

import com.meetingintelligence.rag_service.service.AskService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/rag")
public class AskController {

    private final AskService askService;

    public AskController(AskService askService) {
        this.askService = askService;
    }

    @PostMapping("/ask")
    Map<String, String> ask(@RequestBody Map<String, String> body,
                            @RequestHeader("X-User-Email") String email) {
        Long meetingId = Long.valueOf(body.get("meetingId"));
        return Map.of("answer", askService.ask(body.get("question"), meetingId, email));
    }
}