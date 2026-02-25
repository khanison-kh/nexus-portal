package com.edt.repository;

import com.edt.model.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByStatus(Ticket.TicketStatus status);

    List<Ticket> findByModificationType(Ticket.ModificationType modificationType);

    List<Ticket> findByStatusAndModificationType(
            Ticket.TicketStatus status,
            Ticket.ModificationType modificationType
    );
}
