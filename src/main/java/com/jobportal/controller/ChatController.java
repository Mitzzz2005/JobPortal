package com.jobportal.controller;

import com.jobportal.chatbot.ChatService;
import com.jobportal.dto.ChatRequest;
import com.jobportal.dto.ChatResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ResponseEntity<ChatResponse> getChatResponse(@RequestBody ChatRequest request) {
        String reply = chatService.getReply(request.getMessage());
        return ResponseEntity.ok(new ChatResponse(reply));
    }
}
