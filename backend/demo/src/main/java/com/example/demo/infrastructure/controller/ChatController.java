package com.example.demo.infrastructure.controller;

import com.example.demo.domain.model.Chat;
import com.example.demo.domain.model.User;
import com.example.demo.domain.port.in.ChatUseCase;
import com.example.demo.domain.port.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Controlador REST para operaciones de chats.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/chats")
@RequiredArgsConstructor
public class ChatController {

    private final ChatUseCase chatUseCase;
    private final UserRepositoryPort userRepository;

    @GetMapping
    public Flux<ChatResponse> getChats(@RequestParam String userId) {
        return chatUseCase.findChatsByUser(userId)
                .flatMap(chat -> enrichChatWithContactName(chat, userId));
    }

    private Mono<ChatResponse> enrichChatWithContactName(Chat chat, String currentUserId) {
        if (chat.getType() != Chat.ChatType.PRIVATE) {
            return Mono.just(ChatResponse.fromDomain(chat));
        }
        
        String otherUserId = chat.getMemberIds().stream()
                .filter(id -> !id.equals(currentUserId))
                .findFirst()
                .orElse(null);
        
        if (otherUserId == null) {
            return Mono.just(ChatResponse.fromDomain(chat));
        }
        
        return userRepository.findById(otherUserId)
                .map(otherUser -> ChatResponse.fromDomain(enrichPrivateChat(chat, otherUser.getDisplayName())))
                .defaultIfEmpty(ChatResponse.fromDomain(chat));
    }

    @GetMapping("/{chatId}")
    public Mono<ResponseEntity<?>> getChat(
            @PathVariable String chatId,
            @RequestParam String userId) {
        
        return chatUseCase.findById(chatId, userId)
                .map(chat -> ResponseEntity.ok(ChatResponse.fromDomain(chat)));
    }

    @PostMapping("/private/{userId1}/{userId2}")
    public Mono<ChatResponse> getOrCreatePrivateChat(
            @PathVariable String userId1,
            @PathVariable String userId2) {
        
        return chatUseCase.findOrCreatePrivateChat(userId1, userId2)
                .flatMap(chat -> enrichPrivateChatWithContactName(chat, userId1));
    }

    private Mono<ChatResponse> enrichPrivateChatWithContactName(Chat chat, String currentUserId) {
        String otherUserId = chat.getMemberIds().stream()
                .filter(id -> !id.equals(currentUserId))
                .findFirst()
                .orElse(null);
        
        if (otherUserId == null) {
            return Mono.just(ChatResponse.fromDomain(chat));
        }
        
        return userRepository.findById(otherUserId)
                .map(otherUser -> ChatResponse.fromDomain(enrichPrivateChat(chat, otherUser.getDisplayName())))
                .defaultIfEmpty(ChatResponse.fromDomain(chat));
    }

    @PostMapping("/group")
    public Mono<ResponseEntity<?>> createGroup(@RequestBody CreateGroupRequest request) {
        
        ChatUseCase.CreateGroupCommand command = new ChatUseCase.CreateGroupCommand(
                request.name(),
                request.description(),
                request.createdBy(),
                request.memberIds()
        );
        
        return chatUseCase.createGroup(command)
                .map(chat -> ResponseEntity.status(HttpStatus.CREATED)
                        .body(ChatResponse.fromDomain(chat)));
    }

    @PutMapping("/{chatId}")
    public Mono<ResponseEntity<?>> updateGroup(
            @PathVariable String chatId,
            @RequestParam String userId,
            @RequestBody UpdateGroupRequest request) {
        
        ChatUseCase.UpdateGroupCommand command = new ChatUseCase.UpdateGroupCommand(
                request.name(),
                request.description(),
                request.avatarUrl()
        );
        
        return chatUseCase.updateGroup(chatId, userId, command)
                .map(chat -> ResponseEntity.ok(ChatResponse.fromDomain(chat)));
    }

    @PostMapping("/{chatId}/members")
    public Mono<ResponseEntity<?>> addMembers(
            @PathVariable String chatId,
            @RequestParam String userId,
            @RequestBody AddMembersRequest request) {
        
        return chatUseCase.addMembersToGroup(chatId, userId, Set.copyOf(request.memberIds()))
                .map(chat -> ResponseEntity.ok(ChatResponse.fromDomain(chat)));
    }

    @DeleteMapping("/{chatId}/members/{memberId}")
    public Mono<ResponseEntity<?>> removeMember(
            @PathVariable String chatId,
            @PathVariable String memberId,
            @RequestParam String userId) {
        
        return chatUseCase.removeMemberFromGroup(chatId, userId, memberId)
                .thenReturn(ResponseEntity.ok(Map.of("message", "Member removed")));
    }

    @DeleteMapping("/{chatId}/leave")
    public Mono<ResponseEntity<?>> leaveGroup(
            @PathVariable String chatId,
            @RequestParam String userId) {
        
        return chatUseCase.leaveGroup(chatId, userId)
                .thenReturn(ResponseEntity.ok(Map.of("message", "Left group successfully")));
    }

    @DeleteMapping("/{chatId}")
    public Mono<ResponseEntity<?>> deleteChat(
            @PathVariable String chatId,
            @RequestParam String userId) {
        
        return chatUseCase.deleteChat(chatId, userId)
                .thenReturn(ResponseEntity.ok(Map.of("message", "Chat deleted")));
    }

    private Chat enrichPrivateChat(Chat chat, String otherUserName) {
        return chat.toBuilder()
                .name(otherUserName)
                .build();
    }

    // ═══════════════════════════════════════════════════════════════════
    // REQUEST DTOs
    // ═══════════════════════════════════════════════════════════════════

    public record CreateGroupRequest(
            String name,
            String description,
            String createdBy,
            Set<String> memberIds
    ) {}

    public record UpdateGroupRequest(
            String name,
            String description,
            String avatarUrl
    ) {}

    public record AddMembersRequest(
            Set<String> memberIds
    ) {}

    // ═══════════════════════════════════════════════════════════════════
    // RESPONSE DTO
    // ═══════════════════════════════════════════════════════════════════

    public record ChatResponse(
            String id,
            String type,
            String name,
            String description,
            String avatarUrl,
            Set<String> memberIds,
            Set<String> adminIds,
            String createdBy,
            String lastMessagePreview,
            String lastMessageAt,
            boolean active
    ) {
        public static ChatResponse fromDomain(Chat chat) {
            return new ChatResponse(
                    chat.getId(),
                    chat.getType() != null ? chat.getType().name() : "PRIVATE",
                    chat.getName(),
                    chat.getDescription(),
                    chat.getAvatarUrl(),
                    chat.getMemberIds(),
                    chat.getAdminIds(),
                    chat.getCreatedBy(),
                    chat.getLastMessagePreview(),
                    chat.getLastMessageAt() != null ? chat.getLastMessageAt().toString() : null,
                    chat.isActive()
            );
        }
    }
}
