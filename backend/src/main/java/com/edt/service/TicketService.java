package com.edt.service;

import com.edt.model.entity.Ticket;
import com.edt.repository.TicketRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TicketService {

    private static final Logger log = LoggerFactory.getLogger(TicketService.class);
    private final TicketRepository repository;

    public TicketService(TicketRepository repository) {
        this.repository = repository;
    }

    public List<Ticket> getAll() {
        log.info("Service: get all tickets");
        return repository.findAll();
    }

    public List<Ticket> getFiltered(Ticket.TicketStatus status,
                                    Ticket.ModificationType modificationType) {

        log.info("Service: get tickets with filters status={} modificationType={}",
                status, modificationType);

        if (status != null && modificationType != null) {
            return repository.findByStatusAndModificationType(status, modificationType);
        }

        if (status != null) {
            return repository.findByStatus(status);
        }

        if (modificationType != null) {
            return repository.findByModificationType(modificationType);
        }

        return repository.findAll();
    }

    public Optional<Ticket> getById(Long id) {
        log.info("Service: get ticket with ID {}", id);
        return repository.findById(id);
    }

    public Ticket create(Ticket ticket) {
        log.info("Service: creating a new ticket");
        log.debug("Value: {}", ticket);

        Ticket saved = repository.save(ticket);

        log.info("Service: ticket created with ID {}", saved.getId());
        return saved;
    }

    public Optional<Ticket> update(Long id, Ticket ticket) {
        log.info("Service: updating ticket with ID {}", id);
        log.debug("Value: {}", ticket);

        return repository.findById(id)
                .map(existing -> {

                    log.debug("Existing ticket before update: {}", existing);

                    existing.setRequest_reason(ticket.getRequest_reason());
                    existing.setStatus(ticket.getStatus());
                    existing.setCourseFrom(ticket.getCourseFrom());
                    existing.setModificationType(ticket.getModificationType());

                    Ticket updated = repository.save(existing);

                    log.info("Service: ticket {} updated", id);
                    log.debug("Updated ticket: {}", updated);

                    return updated;
                });
    }

    public void delete(Long id) {
        log.info("Service: delete ticket with ID {}", id);
        repository.deleteById(id);
        log.info("Service: ticket {} deleted", id);
    }
}
