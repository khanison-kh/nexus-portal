package com.edt.repository;

import com.edt.model.entity.Notification;
import com.edt.model.entity.identity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByRecipientOrderByCreatedAtDesc(User recipient);

    long countByRecipientAndStatus(User recipient, Notification.NotificationStatus status);

    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.status = :readStatus WHERE n.recipient = :user AND n.status = :unreadStatus")
    void markAllAsReadForUser(
        @Param("user") User user, 
        @Param("readStatus") Notification.NotificationStatus readStatus,
        @Param("unreadStatus") Notification.NotificationStatus unreadStatus
    );
}