package com.PetConnect.controllers;

import com.PetConnect.entities.Notification;
import com.PetConnect.entities.User;
import com.PetConnect.repositories.NotificationRepository;
import com.PetConnect.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public ResponseEntity<?> listAll() {
        Optional<User> userOpt = getAuthenticatedUser();
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(403).build();
        }
        List<Notification> notifications =
                notificationRepository.findByRecipientIdOrderByCreatedAtDesc(userOpt.get().getId());
        return ResponseEntity.ok(notifications.stream().map(this::toResponse).toList());
    }

    @GetMapping("/pending")
    public ResponseEntity<?> listPending() {
        Optional<User> userOpt = getAuthenticatedUser();
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(403).build();
        }
        List<Notification> notifications =
                notificationRepository.findByRecipientIdAndLidaFalseOrderByCreatedAtDesc(userOpt.get().getId());
        return ResponseEntity.ok(notifications.stream().map(this::toResponse).toList());
    }

    @GetMapping("/count")
    public ResponseEntity<?> countUnread() {
        Optional<User> userOpt = getAuthenticatedUser();
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(403).build();
        }
        long count = notificationRepository.countByRecipientIdAndLidaFalse(userOpt.get().getId());
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("naoLidas", count);
        response.put("possuiPendentes", count > 0);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<?> markAsRead(@PathVariable Long id) {
        Optional<User> userOpt = getAuthenticatedUser();
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(403).build();
        }

        Optional<Notification> notifOpt = notificationRepository.findById(id);
        if (notifOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Notification notification = notifOpt.get();
        if (!notification.getRecipient().getId().equals(userOpt.get().getId())) {
            return ResponseEntity.status(403).body("Acesso negado a esta notificação.");
        }

        notification.setLida(true);
        notificationRepository.save(notification);
        return ResponseEntity.ok(toResponse(notification));
    }

    private Optional<User> getAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email);
    }

    private Map<String, Object> toResponse(Notification n) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", n.getId());
        m.put("tipo", n.getType());
        m.put("mensagem", n.getMessage());
        m.put("lida", n.isLida());
        m.put("createdAt", n.getCreatedAt());
        return m;
    }
}
