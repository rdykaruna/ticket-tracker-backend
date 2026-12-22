package com.karuna.ticket_tracker.repository;

import com.karuna.ticket_tracker.model.Ticket;
import com.karuna.ticket_tracker.model.TicketPriority;
import com.karuna.ticket_tracker.model.TicketStatus;
import com.karuna.ticket_tracker.model.TicketType;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface TicketRepository extends MongoRepository<Ticket, String> {
    List<Ticket> findByStatus(TicketStatus status);
    List<Ticket> findByType(TicketType type);
    List<Ticket> findByStatusAndType(TicketStatus status, TicketType type);
    List<Ticket> findByPriority(TicketPriority priority);
}
