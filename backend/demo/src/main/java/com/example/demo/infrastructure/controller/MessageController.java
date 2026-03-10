package com.example.demo.infrastructure.controller;

import com.example.demo.domain.model.Message;
import com.example.demo.domain.port.in.MessageUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

/**
 * Controlador REST para operaciones de mensajes.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageUseCase messageUseCase;

    @GetMapping("/chat/{chatId}")
    public Flux<MessageResponse> getChatHistory(
            @PathVariable String chatId,
            @RequestParam String userId,
            @RequestParam(required = false) String beforeMessageId,
            @RequestParam(defaultValue = "50") int limit) {
        
        return messageUseCase.getChatHistory(chatId, userId, beforeMessageId, limit)
                .map(MessageResponse::fromDomain);
    }

    @PostMapping
    public Mono<ResponseEntity<?>> sendMessage(@RequestBody SendMessageRequest request) {
        
        MessageUseCase.SendMessageCommand command = new MessageUseCase.SendMessageCommand(
                request.chatId(),
                request.senderId(),
                request.content(),
                request.type() != null ? Message.MessageType.valueOf(request.type()) : Message.MessageType.TEXT,
                request.replyToMessageId(),
                request.mediaUrls()
        );
        
        return messageUseCase.sendMessage(command)
                .map(message -> ResponseEntity.status(HttpStatus.CREATED)
                        .body(MessageResponse.fromDomain(message)));
    }

    @PutMapping("/{chatId}/read")
    public Mono<ResponseEntity<?>> markAsRead(
            @PathVariable String chatId,
            @RequestParam String userId) {
        
        return messageUseCase.markMessagesAsRead(chatId, userId)
                .map(count -> ResponseEntity.ok(Map.of("markedAsRead", count)));
    }

    @GetMapping("/{chatId}/unread")
    public Mono<ResponseEntity<?>> getUnreadCount(
            @PathVariable String chatId,
            @RequestParam String userId) {
        
        return messageUseCase.countUnreadMessages(chatId, userId)
                .map(count -> ResponseEntity.ok(Map.of("unreadCount", count)));
    }

    @DeleteMapping("/{messageId}")
    public Mono<ResponseEntity<?>> deleteMessage(
            @PathVariable String messageId,
            @RequestParam String userId) {
        
        return messageUseCase.deleteMessage(messageId, userId)
                .thenReturn(ResponseEntity.ok(Map.of("message", "Message deleted")));
    }

    @PostMapping("/{chatId}/typing")
    public Mono<ResponseEntity<?>> notifyTyping(
            @PathVariable String chatId,
            @RequestParam String userId,
            @RequestBody TypingRequest request) {
        
        return messageUseCase.notifyTyping(chatId, userId, request.isTyping())
                .thenReturn(ResponseEntity.ok(Map.of("message", "Typing notification sent")));
    }

    // ═══════════════════════════════════════════════════════════════
    // REQUEST DTOs
    // ═══════════════════════════════════════════════════════════════

    public record SendMessageRequest(
            String chatId,
            String senderId,
            String content,
            String type,
            String replyToMessageId,
            List<String> mediaUrls
    ) {}

    public record TypingRequest(
            boolean isTyping
    ) {}

    // ═══════════════════════════════════════════════════════════════
    // RESPONSE DTO
    // ═══════════════════════════════════════════════════════════════

    public record MessageResponse(
            String id,
            String chatId,
            String senderId,
            String content,
            String type,
            String status,
            String sentAt,
            String deliveredAt,
            String readAt,
            String replyToMessageId,
            List<String> mediaUrls,
            boolean deleted
    ) {
        public static MessageResponse fromDomain(Message message) {
            return new MessageResponse(
                    message.getId(),
                    message.getChatId(),
                    message.getSenderId(),
                    message.getContent(),
                    message.getType() != null ? message.getType().name() : "TEXT",
                    message.getStatus() != null ? message.getStatus().name() : "SENT",
                    message.getSentAt() != null ? message.getSentAt().toString() : null,
                    message.getDeliveredAt() != null ? message.getDeliveredAt().toString() : null,
                    message.getReadAt() != null ? message.getReadAt().toString() : null,
                    message.getReplyToMessageId(),
                    message.getMediaUrls(),
                    message.isDeleted()
            );
        }
    }
}
