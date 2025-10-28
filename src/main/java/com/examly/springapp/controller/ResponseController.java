package com.examly.springapp.controller;

import com.examly.springapp.dto.ResponseRequestDto;
import com.examly.springapp.model.Response;
import com.examly.springapp.service.ResponseService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/responses")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8081"})
public class ResponseController {
    private final ResponseService responseService;

    public ResponseController(ResponseService responseService) {
        this.responseService = responseService;
    }

    @PostMapping("/{ticketId}")
    public ResponseEntity<?> createResponse(@PathVariable Long ticketId, @Valid @RequestBody ResponseRequestDto dto) {
        try {
            Response response = responseService.createResponse(ticketId, dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(toDto(response));
        } catch (EntityNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorMessage("Ticket not found"));
        }
    }

    @GetMapping
    public List<ResponseDetailsDto> getAllResponses() {
        return responseService.getAllResponses().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getResponseById(@PathVariable Long id) {
        try {
            Response response = responseService.getResponseById(id);
            return ResponseEntity.ok(toDto(response));
        } catch (EntityNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorMessage("Response not found"));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateResponse(@PathVariable Long id, @Valid @RequestBody ResponseRequestDto dto) {
        try {
            Response updated = responseService.updateResponse(id, dto);
            return ResponseEntity.ok(toDto(updated));
        } catch (EntityNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorMessage("Response not found"));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteResponse(@PathVariable Long id) {
        try {
            responseService.deleteResponse(id);
            return ResponseEntity.noContent().build();
        } catch (EntityNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorMessage("Response not found"));
        }
    }

    private ResponseDetailsDto toDto(Response response) {
        return new ResponseDetailsDto(
            response.getMessage(),
            response.getRespondedBy(),
            response.getRespondedAt()
        );
    }

    private static class ErrorMessage {
        public String message;
        public ErrorMessage(String m) { message = m; }
    }

    public record ResponseDetailsDto(String message, String respondedBy, java.time.LocalDateTime respondedAt) {}
}