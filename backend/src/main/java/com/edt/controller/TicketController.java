package com.edt.controller;

import com.edt.model.entity.Ticket;
import com.edt.model.entity.Ticket.TicketStatus;
import com.edt.model.entity.Ticket.TicketType;
import com.edt.repository.TicketRepository;
import com.edt.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tickets")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost", "http://localhost:80"})
public class TicketController {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    public TicketController(TicketRepository ticketRepository, UserRepository userRepository) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
    }

    // ---------------------------------------------------------------
    // GET /api/tickets — Liste tous les tickets
    // ---------------------------------------------------------------
    @GetMapping
    public ResponseEntity<List<Ticket>> getAllTickets() {
        return ResponseEntity.ok(ticketRepository.findAll());
    }

    // ---------------------------------------------------------------
    // POST /api/tickets — Créer un ticket
    // ---------------------------------------------------------------
    @PostMapping
    public ResponseEntity<?> createTicket(@RequestBody Map<String, Object> body) {
        String description = (String) body.get("description");
        if (description == null || description.isBlank())
            return ResponseEntity.badRequest().body("La description est obligatoire.");

        Ticket ticket = new Ticket();
        ticket.setDescription(description.trim());
        ticket.setStatus(parseStatus((String) body.get("status"), TicketStatus.PENDING));
        ticket.setType(parseType((String) body.get("type"), TicketType.OTHER));
        ticket.setCreatedAt(LocalDateTime.now());

        // Optional: link to author
        if (body.get("authorId") != null) {
            try {
                Long authorId = Long.parseLong(body.get("authorId").toString());
                userRepository.findById(authorId).ifPresent(ticket::setAuthor);
            } catch (NumberFormatException ignored) {}
        }

        return ResponseEntity.status(201).body(ticketRepository.save(ticket));
    }

    // ---------------------------------------------------------------
    // PUT /api/tickets/{id} — Modifier un ticket
    // ---------------------------------------------------------------
    @PutMapping("/{id}")
    public ResponseEntity<?> updateTicket(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Ticket ticket = ticketRepository.findById(id).orElse(null);
        if (ticket == null) return ResponseEntity.notFound().build();

        if (body.containsKey("description")) ticket.setDescription(((String) body.get("description")).trim());
        if (body.containsKey("status"))      ticket.setStatus(parseStatus((String) body.get("status"), ticket.getStatus()));
        if (body.containsKey("type"))        ticket.setType(parseType((String) body.get("type"), ticket.getType()));

        return ResponseEntity.ok(ticketRepository.save(ticket));
    }

    // ---------------------------------------------------------------
    // DELETE /api/tickets/{id} — Supprimer un ticket
    // ---------------------------------------------------------------
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTicket(@PathVariable Long id) {
        if (!ticketRepository.existsById(id)) return ResponseEntity.notFound().build();
        ticketRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Ticket supprimé."));
    }

    // ---------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------
    private static TicketStatus parseStatus(String s, TicketStatus fallback) {
        if (s == null || s.isBlank()) return fallback;
        try { return TicketStatus.valueOf(s.trim().toUpperCase()); }
        catch (IllegalArgumentException e) { return fallback; }
    }

    private static TicketType parseType(String s, TicketType fallback) {
        if (s == null || s.isBlank()) return fallback;
        try { return TicketType.valueOf(s.trim().toUpperCase()); }
        catch (IllegalArgumentException e) { return fallback; }
    }
}
