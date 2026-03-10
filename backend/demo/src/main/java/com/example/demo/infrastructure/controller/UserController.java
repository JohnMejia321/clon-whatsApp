package com.example.demo.infrastructure.controller;

import com.example.demo.domain.model.User;
import com.example.demo.domain.port.in.UserUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * Controlador REST para operaciones de usuarios.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserUseCase userUseCase;

    @GetMapping("/{userId}")
    public Mono<ResponseEntity<?>> getUser(@PathVariable String userId) {
        return userUseCase.findById(userId)
                .map(user -> ResponseEntity.ok(UserResponse.fromDomain(user)));
    }

    @GetMapping("/search")
    public Flux<UserResponse> searchUsers(
            @RequestParam String query,
            @RequestParam String currentUserId) {
        return userUseCase.searchUsers(query, currentUserId)
                .map(UserResponse::fromDomain);
    }

    @GetMapping("/online")
    public Flux<UserResponse> getOnlineUsers(@RequestParam String currentUserId) {
        return userUseCase.findOnlineUsers(currentUserId)
                .map(UserResponse::fromDomain);
    }

    @PutMapping("/{userId}/profile")
    public Mono<ResponseEntity<?>> updateProfile(
            @PathVariable String userId,
            @RequestBody UpdateProfileRequest request) {
        
        UserUseCase.UpdateProfileCommand command = new UserUseCase.UpdateProfileCommand(
                request.displayName(),
                request.about(),
                request.avatarUrl(),
                request.phone()
        );
        
        return userUseCase.updateProfile(userId, command)
                .map(user -> ResponseEntity.ok(UserResponse.fromDomain(user)));
    }

    @PutMapping("/{userId}/status")
    public Mono<ResponseEntity<?>> updateStatus(
            @PathVariable String userId,
            @RequestBody UpdateStatusRequest request) {
        
        return userUseCase.updateStatus(userId, User.UserStatus.valueOf(request.status()))
                .map(user -> ResponseEntity.ok(UserResponse.fromDomain(user)));
    }

    @PostMapping("/{userId}/block")
    public Mono<ResponseEntity<?>> blockUser(
            @PathVariable String userId,
            @RequestBody Map<String, String> body) {
        
        String userToBlockId = body.get("userId");
        
        return userUseCase.blockUser(userId, userToBlockId)
                .thenReturn(ResponseEntity.ok(Map.of("message", "User blocked successfully")));
    }

    @PostMapping("/{userId}/unblock")
    public Mono<ResponseEntity<?>> unblockUser(
            @PathVariable String userId,
            @RequestBody Map<String, String> body) {
        
        String userToUnblockId = body.get("userId");
        
        return userUseCase.unblockUser(userId, userToUnblockId)
                .thenReturn(ResponseEntity.ok(Map.of("message", "User unblocked successfully")));
    }

    @GetMapping("/{userId}/contacts")
    public Flux<UserResponse> getContacts(@PathVariable String userId) {
        return userUseCase.getContacts(userId)
                .map(UserResponse::fromDomain);
    }

    // ═══════════════════════════════════════════════════════════════
    // REQUEST DTOs
    // ═══════════════════════════════════════════════════════════════

    public record UpdateProfileRequest(
            String displayName,
            String about,
            String avatarUrl,
            String phone
    ) {}

    public record UpdateStatusRequest(
            String status
    ) {}

    // ═══════════════════════════════════════════════════════════════
    // RESPONSE DTO
    // ═══════════════════════════════════════════════════════════════

    public record UserResponse(
            String id,
            String username,
            String email,
            String displayName,
            String avatarUrl,
            String about,
            String phone,
            String status,
            String lastSeen,
            boolean isOnline,
            boolean active
    ) {
        public static UserResponse fromDomain(User user) {
            return new UserResponse(
                    user.getId(),
                    user.getUsername(),
                    user.getEmail(),
                    user.getDisplayName(),
                    user.getAvatarUrl(),
                    user.getAbout(),
                    user.getPhone(),
                    user.getStatus() != null ? user.getStatus().name() : "OFFLINE",
                    user.getLastSeen() != null ? user.getLastSeen().toString() : null,
                    user.isOnline(),
                    user.isActive()
            );
        }
    }
}
