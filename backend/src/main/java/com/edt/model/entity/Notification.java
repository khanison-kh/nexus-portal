package com.edt.model.entity; // CHANGEMENT : On le met dans son propre domaine

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDateTime;

// LES IMPORTS CRITIQUES (On pointe vers les nouveaux dossiers)
import com.edt.model.entity.identity.User; 
import com.edt.model.entity.timetable.TimetableEvent;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default 
    private NotificationStatus status = NotificationStatus.UNREAD;

    @ManyToOne
    @JoinColumn(name = "author_id")
    private User author;

    @ManyToOne
    @JoinColumn(name = "recipient_id", nullable = false)
    private User recipient;

    @ManyToOne
    @JoinColumn(name = "event_id") // Change le nom pour être plus clair
    private TimetableEvent event; // On pointe vers la classe globale

    // AJOUT : Lien optionnel vers le ticket qui a généré la notification
    @ManyToOne
    @JoinColumn(name = "ticket_id")
    private Ticket ticket;

    @Enumerated(EnumType.STRING)
    private ActionType actionType;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    public enum NotificationStatus {
        UNREAD, READ, ARCHIVED 
    }

    public enum ActionType {
        COURSE_CANCELLED, 
        COURSE_ADDED,     
        COURSE_UPDATED,
        TICKET_CREATED,   
        TICKET_APPROVED,  
        TICKET_REJECTED   
    }
}