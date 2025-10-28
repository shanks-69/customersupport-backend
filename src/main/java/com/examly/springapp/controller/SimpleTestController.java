package com.examly.springapp.controller;

import com.examly.springapp.model.Ticket;
import com.examly.springapp.service.TicketService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/simple")
@CrossOrigin(origins = "*")
public class SimpleTestController {
    
    private final TicketService ticketService;
    
    public SimpleTestController(TicketService ticketService) {
        this.ticketService = ticketService;
    }
    
    @GetMapping("/test")
    public ResponseEntity<Map<String, String>> test() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "working");
        response.put("message", "API is running");
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/create-ticket")
    public ResponseEntity<Map<String, Object>> createSimpleTicket() {
        try {
            Ticket ticket = Ticket.builder()
                .subject("Simple Test Ticket")
                .description("This is a simple test ticket created without validation")
                .priority(Ticket.TicketPriority.HIGH)
                .createdBy("system")
                .build();
            
            Ticket saved = ticketService.createTicket(ticket);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("id", saved.getId());
            response.put("subject", saved.getSubject());
            response.put("status", saved.getStatus().toString());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            response.put("type", e.getClass().getSimpleName());
            return ResponseEntity.badRequest().body(response);
        }
    }
}