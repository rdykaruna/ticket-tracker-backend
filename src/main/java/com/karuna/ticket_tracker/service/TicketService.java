package com.karuna.ticket_tracker.service;

import com.karuna.ticket_tracker.dto.CreateTicketRequest;
import com.karuna.ticket_tracker.dto.TicketResponse;
import com.karuna.ticket_tracker.dto.UpdateTicketRequest;
import com.karuna.ticket_tracker.exception.ResourceNotFoundException;
import com.karuna.ticket_tracker.model.Ticket;
import com.karuna.ticket_tracker.model.TicketPriority;
import com.karuna.ticket_tracker.model.TicketStatus;
import com.karuna.ticket_tracker.model.TicketType;
import com.karuna.ticket_tracker.repository.TicketRepository;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.time.Instant;
import java.util.List;

@Service
public class TicketService {

    private static final Logger log = LoggerFactory.getLogger(TicketService.class);

    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public TicketResponse createTicket(CreateTicketRequest request) {
        Instant now = Instant.now();

        Ticket ticket = new Ticket();
        ticket.setTitle(request.title().trim());
        ticket.setDescription(request.description());
        ticket.setType(request.type());
        ticket.setStatus(TicketStatus.OPEN);
        ticket.setPriority(request.priority() != null ? request.priority() : TicketPriority.MEDIUM);
        ticket.setAssignee(request.assignee());
        ticket.setCreatedAt(now);
        ticket.setUpdatedAt(now);

        Ticket saved = ticketRepository.save(ticket);

        log.info("Created ticket id={} with status={}", saved.getId(), saved.getStatus());

        return TicketResponse.fromEntity(saved);
    }

    public List<TicketResponse> getAllTickets(TicketStatus status, TicketType type) {
        log.debug("Fetching tickets with status={} and type={}", status, type);

        List<Ticket> tickets;
        if (status != null && type != null) {
            tickets = ticketRepository.findByStatusAndType(status, type);
        } else if (status != null) {
            tickets = ticketRepository.findByStatus(status);
        } else if (type != null) {
            tickets = ticketRepository.findByType(type);
        } else {
            tickets = ticketRepository.findAll();
        }

        return tickets.stream()
                .map(TicketResponse::fromEntity)
                .toList();
    }

    public TicketResponse getTicketById(String id) {
        Ticket ticket = findTicketOrThrow(id);
        return TicketResponse.fromEntity(ticket);
    }

    public TicketResponse updateTicket(String id, UpdateTicketRequest request) {
        Ticket ticket = findTicketOrThrow(id);

        if (request.title() != null) {
            ticket.setTitle(request.title().trim());
        }
        if (request.description() != null) {
            ticket.setDescription(request.description());
        }
        if (request.type() != null) {
            ticket.setType(request.type());
        }
        if (request.status() != null) {
            ticket.setStatus(request.status());
        }
        if (request.priority() != null) {
            ticket.setPriority(request.priority());
        }
        if (request.assignee() != null) {
            ticket.setAssignee(request.assignee());
        }
        ticket.setUpdatedAt(Instant.now());

        Ticket updated = ticketRepository.save(ticket);

        log.info("Updated ticket id={} with status={}", updated.getId(), updated.getStatus());

        return TicketResponse.fromEntity(updated);
    }

    public void deleteTicket(String id) {
        Ticket ticket = findTicketOrThrow(id);
        ticketRepository.delete(ticket);
        log.info("Deleted ticket id={}", id);
    }

    private Ticket findTicketOrThrow(String id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Ticket not found with id={}", id);
                    return new ResourceNotFoundException("Ticket not found with id: " + id);
                });
    }
}
