package com.examly.springapp.service;

import com.examly.springapp.dto.TicketRequestDto;
import com.examly.springapp.model.Ticket;
import com.examly.springapp.model.Response;
import com.examly.springapp.repository.TicketRepository;
import com.examly.springapp.repository.ResponseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityNotFoundException;

@Service
public class TicketService {
    private final TicketRepository ticketRepository;
    private final ResponseRepository responseRepository;

    public TicketService(TicketRepository ticketRepository, ResponseRepository responseRepository) {
        this.ticketRepository = ticketRepository;
        this.responseRepository = responseRepository;
    }

    @Transactional
    public Ticket createTicket(Ticket ticket) {
        validateTicket(ticket);
        ticket.setStatus(Ticket.TicketStatus.OPEN);
        LocalDateTime now = LocalDateTime.now();
        ticket.setCreatedAt(now);
        ticket.setUpdatedAt(now);
        return ticketRepository.save(ticket);
    }
    
    private void validateTicket(Ticket ticket) {
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket cannot be null");
        }
        if (ticket.getSubject() == null || ticket.getSubject().trim().isEmpty()) {
            throw new IllegalArgumentException("Subject is required");
        }
        if (ticket.getSubject().length() < 5 || ticket.getSubject().length() > 100) {
            throw new IllegalArgumentException("Subject must be between 5 and 100 characters");
        }
        if (ticket.getDescription() == null || ticket.getDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("Description is required");
        }
        if (ticket.getDescription().length() < 10 || ticket.getDescription().length() > 1000) {
            throw new IllegalArgumentException("Description must be between 10 and 1000 characters");
        }
        if (ticket.getCreatedBy() == null || ticket.getCreatedBy().trim().isEmpty()) {
            throw new IllegalArgumentException("Created by is required");
        }
        if (ticket.getCreatedBy().length() < 2 || ticket.getCreatedBy().length() > 50) {
            throw new IllegalArgumentException("Created by must be between 2 and 50 characters");
        }
    }

    @Transactional(readOnly = true)
    public List<Ticket> getAllTickets() {
        List<Ticket> tickets = ticketRepository.findAll();
        tickets.forEach(ticket -> ticket.getResponses().size());
        return tickets;
    }

    @Transactional(readOnly = true)
    public Optional<Ticket> getTicketById(Long ticketId) {
        Optional<Ticket> ticketOpt = ticketRepository.findById(ticketId);
        ticketOpt.ifPresent(ticket -> ticket.getResponses().size());
        return ticketOpt;
    }

    @Transactional
    public Ticket updateTicketStatus(Long ticketId, Ticket.TicketStatus status) {
        if (ticketId == null) {
            throw new IllegalArgumentException("Ticket ID cannot be null");
        }
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        Ticket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new EntityNotFoundException("Ticket not found with ID: " + ticketId));
        ticket.setStatus(status);
        ticket.setUpdatedAt(LocalDateTime.now());
        return ticketRepository.save(ticket);
    }

    @Transactional
    public Response addResponseToTicket(Long ticketId, Response response) {
        if (ticketId == null) {
            throw new IllegalArgumentException("Ticket ID cannot be null");
        }
        if (response == null) {
            throw new IllegalArgumentException("Response cannot be null");
        }
        validateResponse(response);
        
        Ticket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new EntityNotFoundException("Ticket not found with ID: " + ticketId));
        
        response.setTicket(ticket);
        response.setRespondedAt(LocalDateTime.now());
        Response savedResponse = responseRepository.save(response);
        
        if (ticket.getStatus() == Ticket.TicketStatus.OPEN) {
            ticket.setStatus(Ticket.TicketStatus.IN_PROGRESS);
            ticket.setUpdatedAt(LocalDateTime.now());
            ticketRepository.save(ticket);
        }
        return savedResponse;
    }
    
    private void validateResponse(Response response) {
        if (response.getMessage() == null || response.getMessage().trim().isEmpty()) {
            throw new IllegalArgumentException("Response message is required");
        }
        if (response.getMessage().length() > 500) {
            throw new IllegalArgumentException("Response message must be at most 500 characters");
        }
        if (response.getRespondedBy() == null || response.getRespondedBy().trim().isEmpty()) {
            throw new IllegalArgumentException("Responded by is required");
        }
        if (response.getRespondedBy().length() < 2 || response.getRespondedBy().length() > 50) {
            throw new IllegalArgumentException("Responded by must be between 2 and 50 characters");
        }
    }

    @Transactional(readOnly = true)
    public List<Response> getResponsesForTicket(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new EntityNotFoundException("Ticket not found"));
        return responseRepository.findByTicketOrderByRespondedAtDesc(ticket);
    }

    @Transactional
    public Ticket updateTicket(Long ticketId, TicketRequestDto dto) {
        Ticket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new EntityNotFoundException("Ticket not found"));
        ticket.setSubject(dto.getSubject());
        ticket.setDescription(dto.getDescription());
        ticket.setPriority(Ticket.TicketPriority.valueOf(dto.getPriority()));
        ticket.setUpdatedAt(LocalDateTime.now());
        return ticketRepository.save(ticket);
    }

    @Transactional
    public void deleteTicket(Long ticketId) {
        if (!ticketRepository.existsById(ticketId)) {
            throw new EntityNotFoundException("Ticket not found");
        }
        ticketRepository.deleteById(ticketId);
    }
}