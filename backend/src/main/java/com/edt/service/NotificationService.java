package com.edt.service;

import com.edt.model.entity.Ticket;
import com.edt.model.entity.Notification; 
import com.edt.model.entity.identity.User;
import com.edt.model.entity.timetable.TimetableEvent;
import com.edt.repository.NotificationRepository;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import jakarta.mail.internet.MimeMessage;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Autowired
    private TemplateEngine templateEngine;

    public List<Notification> getNotificationsForUser(User user) {
        return notificationRepository.findByRecipientOrderByCreatedAtDesc(user);
    }

    public Long getUnreadCountForUser(User user) {
        return notificationRepository.countByRecipientAndStatus(user, Notification.NotificationStatus.UNREAD);
    }

    public void notifyTicketCreation(Ticket ticket, User responsableEDT) {
        String courseName = (ticket.getCourseFrom() != null) 
                             ? ticket.getCourseFrom().getSummary() : "Cours inconnu";
                             
        String summary = "Nouveau ticket de " + ticket.getAuthor().getEmail() + " pour " + courseName;

        Notification notif = Notification.builder()
                .recipient(responsableEDT)
                .author(ticket.getAuthor())
                .event(ticket.getCourseFrom())
                .ticket(ticket)
                .actionType(Notification.ActionType.TICKET_CREATED)
                .content(summary)
                .status(Notification.NotificationStatus.UNREAD)
                .build();
        notificationRepository.save(notif);

        sendHtmlEmail(responsableEDT.getEmail(), "EDT : Nouveau ticket à traiter", ticket);
    }

    public void notifyTicketDecision(Ticket ticket) {
        String decision = (ticket.getStatus() == Ticket.TicketStatus.APPROVED) ? "acceptée" : "refusée";
        
        Notification notif = Notification.builder()
                .recipient(ticket.getAuthor())
                .event(ticket.getCourseFrom())
                .ticket(ticket)
                .actionType(ticket.getStatus() == Ticket.TicketStatus.APPROVED ? 
                             Notification.ActionType.TICKET_APPROVED : 
                             Notification.ActionType.TICKET_REJECTED)
                .content("Votre demande a été " + decision)
                .status(Notification.NotificationStatus.UNREAD)
                .build();
        notificationRepository.save(notif);

        sendHtmlEmail(ticket.getAuthor().getEmail(), "EDT : Décision sur votre ticket", ticket);
    }

    @Transactional
    public void markAsRead(Long notificationId) {
        notificationRepository.findById(notificationId).ifPresent(notif -> {
            notif.setStatus(Notification.NotificationStatus.READ);
            notificationRepository.save(notif);
        });
    }

    /**
     * CORRECTION : On envoie les Enums en paramètres pour éviter l'erreur de SemanticException
     */
    @Transactional
    public void markAllUserNotificationsAsRead(User user) {
        notificationRepository.markAllAsReadForUser(
            user, 
            Notification.NotificationStatus.READ, 
            Notification.NotificationStatus.UNREAD
        );
    }

    public void deleteNotification(Long id) {
        notificationRepository.deleteById(id);
    }

    private void sendHtmlEmail(String to, String subject, Ticket ticket) {
        if (mailSender == null) return;

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            Context context = new Context();
            context.setVariable("userName", ticket.getAuthor().getEmail());
            
            TimetableEvent event = ticket.getCourseFrom();
            String courseTitle = (event != null) ? event.getSummary() : "N/A";
            String roomsLabel = (event != null && !event.getRooms().isEmpty()) 
                                ? event.getRooms().stream().map(r -> r.getName()).collect(Collectors.joining(", ")) 
                                : "Non définie";

            context.setVariable("courseName", courseTitle);
            context.setVariable("status", ticket.getStatus().toString());
            context.setVariable("room", roomsLabel);
            
            helper.setTo(to);
            helper.setSubject(subject);
            String htmlContent = templateEngine.process("notification-mail", context);
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}