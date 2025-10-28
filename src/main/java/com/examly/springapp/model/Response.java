package com.examly.springapp.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
public class Response {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 500)
    @Column(nullable = false, length = 500)
    private String message;

    @NotBlank
    @Size(min = 2, max = 50)
    @Column(nullable = false, length = 50)
    private String respondedBy;

    @NotNull
    @Column(nullable = false)
    private LocalDateTime respondedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    public Response() {}

    public Response(Long id, String message, String respondedBy, LocalDateTime respondedAt, Ticket ticket) {
        this.id = id;
        this.message = message;
        this.respondedBy = respondedBy;
        this.respondedAt = respondedAt;
        this.ticket = ticket;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public String getRespondedBy() { return respondedBy; }
    public void setRespondedBy(String respondedBy) { this.respondedBy = respondedBy; }
    
    public LocalDateTime getRespondedAt() { return respondedAt; }
    public void setRespondedAt(LocalDateTime respondedAt) { this.respondedAt = respondedAt; }
    
    public Ticket getTicket() { return ticket; }
    public void setTicket(Ticket ticket) { this.ticket = ticket; }

    public static ResponseBuilder builder() { return new ResponseBuilder(); }

    public static class ResponseBuilder {
        private Long id;
        private String message;
        private String respondedBy;
        private LocalDateTime respondedAt;
        private Ticket ticket;

        public ResponseBuilder id(Long id) { this.id = id; return this; }
        public ResponseBuilder message(String message) { this.message = message; return this; }
        public ResponseBuilder respondedBy(String respondedBy) { this.respondedBy = respondedBy; return this; }
        public ResponseBuilder respondedAt(LocalDateTime respondedAt) { this.respondedAt = respondedAt; return this; }
        public ResponseBuilder ticket(Ticket ticket) { this.ticket = ticket; return this; }
        public Response build() { return new Response(id, message, respondedBy, respondedAt, ticket); }
    }
}
