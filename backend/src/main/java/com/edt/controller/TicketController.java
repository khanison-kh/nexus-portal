package com.edt.controller;

import com.edt.model.entity.Ticket;

import com.edt.service.TicketService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/test/tickets")
@CrossOrigin(origins = {"http://localhost:4200/", "http://localhost/", "http://localhost:80"})
public class TicketController
{
    private static final Logger log = LoggerFactory.getLogger(TicketController.class);
    private final TicketService service;

    public TicketController(TicketService service) {
        this.service = service;
    }

    @GetMapping(value = "/all")
    public List<Ticket> getAll(
            @RequestParam(required = false) Ticket.TicketStatus status,
            @RequestParam(required = false) Ticket.ModificationType modificationType
    ) {
        log.info("Request: get tickets with filters status={} modificationType={}", status, modificationType);
        return service.getFiltered(status, modificationType);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Ticket> getById(@PathVariable Long id)
    {
        log.info("Request: get ticket with id {}", id);

        return service.getById(id)
                .map(ticket -> {
                    log.debug("Ticket found: {}", id);
                    return ResponseEntity.ok(ticket);
                })
                .orElseGet(() -> {
                    log.warn("Ticket {} not found", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @PostMapping(value = "/add")
    public ResponseEntity<Ticket> create(@RequestBody Ticket ticket) {
        log.info("Request: create ticket");
        log.debug("Value: {}", ticket);
        Ticket savedTicket = service.create(ticket);
        log.info("Ticket created with id {}", savedTicket.getId());
        return new ResponseEntity<>(savedTicket, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Ticket> update(@PathVariable Long id, @RequestBody Ticket ticket) {
        log.info("Request: update ticket {}", id);
        log.debug("Value: {}", ticket);

        return service.update(id, ticket)
                .map(updated -> {
                    log.info("Ticket {} updated", id);
                    return ResponseEntity.ok(updated);
                })
                .orElseGet(() -> {
                    log.warn("Cannot update: ticket {} not found", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        log.info("Request: delete ticket {}", id);
        service.delete(id);
        log.info("Ticket {} deleted", id);
        return ResponseEntity.noContent().build();

    }
}
