package com.examly.springapp.service;

import com.examly.springapp.dto.ResponseRequestDto;
import com.examly.springapp.model.Response;
import com.examly.springapp.model.Ticket;
import com.examly.springapp.repository.ResponseRepository;
import com.examly.springapp.repository.TicketRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ResponseService {
    private final ResponseRepository responseRepository;
    private final TicketRepository ticketRepository;

    public ResponseService(ResponseRepository responseRepository, TicketRepository ticketRepository) {
        this.responseRepository = responseRepository;
        this.ticketRepository = ticketRepository;
    }

    @Transactional
    public Response createResponse(Long ticketId, ResponseRequestDto dto) {
        Ticket ticket = ticketRepository.findById(ticketId).orElseThrow(EntityNotFoundException::new);
        Response response = Response.builder()
                .message(dto.getMessage())
                .respondedBy(dto.getRespondedBy())
                .respondedAt(LocalDateTime.now())
                .ticket(ticket)
                .build();
        return responseRepository.save(response);
    }

    public List<Response> getResponsesByTicket(Ticket ticket) {
        return responseRepository.findByTicketOrderByRespondedAtDesc(ticket);
    }

    public List<Response> getAllResponses() {
        return responseRepository.findAll();
    }

    public Response getResponseById(Long id) {
        return responseRepository.findById(id).orElseThrow(EntityNotFoundException::new);
    }

    @Transactional
    public Response updateResponse(Long id, ResponseRequestDto dto) {
        Response response = responseRepository.findById(id).orElseThrow(EntityNotFoundException::new);
        response.setMessage(dto.getMessage());
        response.setRespondedBy(dto.getRespondedBy());
        return responseRepository.save(response);
    }

    @Transactional
    public void deleteResponse(Long id) {
        if (!responseRepository.existsById(id)) {
            throw new EntityNotFoundException("Response not found");
        }
        responseRepository.deleteById(id);
    }
}
