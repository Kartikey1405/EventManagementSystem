package com.college.campusconnect.controller;

import com.college.campusconnect.dto.EventDto;
import com.college.campusconnect.dto.UserDto;
import com.college.campusconnect.service.EventService;
import com.college.campusconnect.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final EventService eventService;

    // Helper method to get the logged-in user's email
    private String getEmailFromPrincipal(Authentication authentication) {
        return authentication.getName();
    }

    @GetMapping("/profile")
    public ResponseEntity<UserDto> getUserProfile(Authentication authentication) {
        String email = getEmailFromPrincipal(authentication);
        return ResponseEntity.ok(userService.getUserProfile(email));
    }

    @GetMapping("/my-events")
    public ResponseEntity<List<EventDto>> getMyRegisteredEvents(Authentication authentication) {
        String email = getEmailFromPrincipal(authentication);
        return ResponseEntity.ok(userService.getMyRegisteredEvents(email));
    }

    @PostMapping("/events/{id}/register")
    public ResponseEntity<String> registerForEvent(
            @PathVariable Long id,
            Authentication authentication
    ) {
        String email = getEmailFromPrincipal(authentication);
        eventService.registerForEvent(id, email);
        return ResponseEntity.ok("Successfully registered for event.");
    }

    @DeleteMapping("/events/{id}/unregister")
    public ResponseEntity<String> unregisterFromEvent(
            @PathVariable Long id,
            Authentication authentication
    ) {
        String email = getEmailFromPrincipal(authentication);
        eventService.unregisterFromEvent(id, email);
        return ResponseEntity.ok("Successfully unregistered from event.");
    }
}