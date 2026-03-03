package com.edt.controller;

import com.edt.model.entity.Ticket;
import com.edt.model.entity.identity.User;
import com.edt.model.entity.timetable.TimetableEvent;
import com.edt.service.NotificationService;
import com.edt.repository.UserRepository;
import com.edt.repository.TicketRepository;
import com.edt.repository.TimetableEventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

import biweekly.ICalendar;
import biweekly.component.VEvent;
import biweekly.property.Summary;

import java.util.List;

@RestController
@RequestMapping("/api/test")
public class TestController {

    private final WebClient webClient = WebClient.create();

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private TimetableEventRepository eventRepository;

    /**
     * Simulation de notification et envoi de mail
     * URL : http://localhost:8080/api/test/notif?email=ton.email@gmail.com
     */
    @GetMapping("/notif")
public ResponseEntity<String> testNotification(@RequestParam String email) {
    try {
        // 1. Récupération de l'utilisateur
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé : " + email));

        // 2. Récupération d'un événement existant
        TimetableEvent realEvent = eventRepository.findAll().stream()
                .findFirst()
                .orElse(null);

        // 3. Création du Ticket (objet "Transient")
        Ticket fakeTicket = new Ticket();
        fakeTicket.setAuthor(user);
        fakeTicket.setStatus(Ticket.TicketStatus.APPROVED);
        fakeTicket.setCourseFrom(realEvent);

        // Utilisation de tes vrais noms d'Enums
        fakeTicket.setModificationType(Ticket.ModificationType.DESCHEDULING); 
        fakeTicket.setRequest_reason("Test de notification automatique");
        fakeTicket.setCreatedAt(java.time.LocalDateTime.now());

        // 4. SAUVEGARDE DU TICKET
        fakeTicket = ticketRepository.save(fakeTicket); 

        // 5. Notification
        notificationService.notifyTicketDecision(fakeTicket);
        return ResponseEntity.ok("Succès ! Ticket #" + fakeTicket.getId() + " créé et mail envoyé à " + email);

    } catch (Exception e) {
        e.printStackTrace();
        return ResponseEntity.internalServerError().body("Erreur : " + e.getMessage());
    }
}

    @GetMapping(value = "/ics", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> getIcsCalendar() {
        String url = "https://edt.univ-lyon1.fr/jsp/custom/modules/plannings/anonymous_cal.jsp?resources=6165&projectId=1&calType=ical&firstDate=2025-08-18&lastDate=2026-08-01";

        try {
            String icsContent = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();  
            return ResponseEntity.ok(icsContent);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Error fetching ICS: " + e.getMessage());
        }
    }

    @GetMapping(value = "/ics/1", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<Summary> getIcsCalendarEvent1() {
        String url = "https://edt.univ-lyon1.fr/jsp/custom/modules/plannings/anonymous_cal.jsp?resources=6165&projectId=1&calType=ical&firstDate=2025-08-18&lastDate=2026-08-01";

        // try {
            String icsContent = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();  

            ICalendar ical = biweekly.Biweekly.parse(icsContent).first();
            // if (ical == null) {
            //     return ResponseEntity.status(500).body("Failed to parse ICS content.");
            // }

            VEvent firstEvent = ical.getEvents().isEmpty() ? null : ical.getEvents().get(0);

            // if (firstEvent == null) {
            //     return ResponseEntity.status(404).body("No events found in ICS.");
            // }

            return ResponseEntity.ok(firstEvent.getSummary());

        // }
        // catch (Exception e) {
        //     return ResponseEntity.internalServerError()
        //             .body("Error fetching ICS: " + e.getMessage());
        // }
    }
}