package com.edt.controller;

import com.edt.model.entity.Notification; // IMPORT ADAPTÉ
import com.edt.model.entity.identity.User;               // IMPORT ADAPTÉ
import com.edt.service.NotificationService;
import com.edt.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserRepository userRepository;

    /**
     * Récupérer toutes les notifications de l'utilisateur connecté
     */
    @GetMapping
    public ResponseEntity<List<Notification>> getUserNotifications(@AuthenticationPrincipal UserDetails userDetails) {
        User user = getUserFromDetails(userDetails);
        return ResponseEntity.ok(notificationService.getNotificationsForUser(user));
    }

    /**
     * Récupérer uniquement le nombre de notifications non lues (pour la pastille du Front)
     */
    @GetMapping("/unread-count")
    public ResponseEntity<Long> getUnreadCount(@AuthenticationPrincipal UserDetails userDetails) {
        User user = getUserFromDetails(userDetails);
        return ResponseEntity.ok(notificationService.getUnreadCountForUser(user));
    }

    /**
     * Marquer une notification précise comme lue
     */
    @PatchMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return ResponseEntity.ok().build();
    }

    /**
     * Marquer TOUTES les notifications de l'utilisateur comme lues
     */
    @PostMapping("/mark-all-read")
    public ResponseEntity<Void> markAllAsRead(@AuthenticationPrincipal UserDetails userDetails) {
        User user = getUserFromDetails(userDetails);
        notificationService.markAllUserNotificationsAsRead(user);
        return ResponseEntity.ok().build();
    }

    /**
     * Supprimer une notification
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNotification(@PathVariable Long id) {
        notificationService.deleteNotification(id);
        return ResponseEntity.ok().build();
    }

    /**
     * Méthode utilitaire : Récupère l'entité User à partir du principal Spring Security
     */
    private User getUserFromDetails(UserDetails userDetails) {
        // Note : Dans la nouvelle structure, UserRepository renvoie souvent un Optional<User>
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé : " + userDetails.getUsername()));
    }
}