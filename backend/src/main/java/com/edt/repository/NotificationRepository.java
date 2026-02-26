package com.edt.repository;

import com.edt.model.entity.Notification; // IMPORT ADAPTÉ
import com.edt.model.entity.identity.User;               // IMPORT ADAPTÉ
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    /**
     * Récupère les notifications d'un utilisateur, de la plus récente à la plus ancienne.
     * Utilisé pour l'affichage du flux de notifications.
     */
    List<Notification> findByRecipientOrderByCreatedAtDesc(User recipient);

    /**
     * Compte le nombre de notifications non lues.
     * Utilisé pour la pastille rouge sur l'icône de cloche.
     */
    long countByRecipientAndStatus(User recipient, Notification.NotificationStatus status);

    /**
     * Marque toutes les notifications d'un utilisateur comme lues en une seule requête SQL.
     * Note : 'READ' doit correspondre exactement à la valeur de ton Enum NotificationStatus.
     */
    @Modifying
    @Query("UPDATE Notification n SET n.status = com.edt.model.entity.notifications.Notification.NotificationStatus.READ " +
           "WHERE n.recipient = :user AND n.status = com.edt.model.entity.notifications.Notification.NotificationStatus.UNREAD")
    void markAllAsReadForUser(@Param("user") User user);
}