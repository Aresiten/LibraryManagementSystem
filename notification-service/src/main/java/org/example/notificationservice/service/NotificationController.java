package org.example.notificationservice.service;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final EmailService emailService;

    @PostMapping("/email")
    public ResponseEntity<Void> sendEmail(@Valid @RequestBody EmailRequest request) {
        emailService.sendEmail(request.getTo(), request.getSubject(), request.getBody());
        return ResponseEntity.ok().build();
    }

    @Data
    public static class EmailRequest {
        @NotBlank(message = "Recipient email is required")
        @Email(message = "Recipient email must be valid")
        private String to;
        @NotBlank(message = "Subject is required")
        private String subject;
        @NotBlank(message = "Body is required")
        private String body;
    }
}
