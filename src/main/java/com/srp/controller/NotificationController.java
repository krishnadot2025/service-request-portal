package com.srp.controller;

import com.srp.model.Notification;
import com.srp.model.User;
import com.srp.service.NotificationService;
import com.srp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired private NotificationService notificationService;
    @Autowired private UserService userService;

    private Long userId(UserDetails ud) {
        return userService.getByEmail(ud.getUsername()).map(User::getId).orElseThrow();
    }

    @GetMapping
    public List<Notification> getAll(@AuthenticationPrincipal UserDetails ud) {
        return notificationService.getForUser(userId(ud));
    }

    @GetMapping("/unread-count")
    public Map<String, Long> unreadCount(@AuthenticationPrincipal UserDetails ud) {
        return Map.of("count", notificationService.countUnread(userId(ud)));
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<?> markRead(@PathVariable Long id) {
        notificationService.markRead(id);
        return ResponseEntity.ok(Map.of("message", "Marked as read"));
    }

    @PutMapping("/read-all")
    public ResponseEntity<?> markAllRead(@AuthenticationPrincipal UserDetails ud) {
        notificationService.markAllRead(userId(ud));
        return ResponseEntity.ok(Map.of("message", "All marked as read"));
    }
}
