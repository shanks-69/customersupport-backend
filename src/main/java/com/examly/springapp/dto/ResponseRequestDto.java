package com.examly.springapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ResponseRequestDto {
    @NotBlank
    @Size(max = 500)
    private String message;

    @NotBlank
    @Size(min = 2, max = 50)
    private String respondedBy;

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public String getRespondedBy() { return respondedBy; }
    public void setRespondedBy(String respondedBy) { this.respondedBy = respondedBy; }
}
