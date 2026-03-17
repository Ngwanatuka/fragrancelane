package com.perfume.ecom.controller;

import com.perfume.ecom.entity.User;
import com.perfume.ecom.service.UserService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/sync")
    public ResponseEntity<User> syncUser(@RequestBody SyncUserRequest request, @AuthenticationPrincipal Jwt jwt) {
        String sub = jwt.getClaimAsString("sub");
        // Cognito access token usually puts username in "username" claim
        String username = request.getUsername();
        if (username == null) {
            username = jwt.getClaimAsString("username");
        }

        return ResponseEntity.ok(userService.syncUser(username, request.getEmail(), sub));
    }

    @GetMapping("/me")
    public ResponseEntity<User> getCurrentUser(@AuthenticationPrincipal Jwt jwt) {
        String sub = jwt.getClaimAsString("sub");
        return userService.findByCognitoSub(sub)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/profile")
    public ResponseEntity<User> updateProfile(@RequestBody User profileData, @AuthenticationPrincipal Jwt jwt) {
        String sub = jwt.getClaimAsString("sub");
        return ResponseEntity.ok(userService.updateProfile(sub, profileData));
    }

    @PostMapping("/contact")
    public ResponseEntity<?> sendContactMessage(@RequestBody com.perfume.ecom.payload.ContactRequest request) {
        if (request.getName() == null || request.getEmail() == null || request.getMessage() == null) {
            return ResponseEntity.badRequest().body("Missing required fields");
        }
        userService.sendContactMessage(request);
        return ResponseEntity.ok().body("{\"message\": \"Message sent successfully\"}");
    }

    @Data
    static class SyncUserRequest {
        private String email;
        private String username;
    }
}
