package org.example.notificationservice.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.common.event.LoanIssuedEvent;
import org.example.common.event.LoanReturnedEvent;
import org.example.common.event.MemberCreatedEvent;
import org.example.notificationservice.service.EmailService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;

import java.util.Map;
import java.util.function.Consumer;

@Configuration
@Slf4j
@RequiredArgsConstructor
public class EventConsumersConfig {
    private final EmailService emailService;

    @Bean
    public Consumer<MemberCreatedEvent> memberCreatedConsumer() {
        return event -> {
            log.info("Received member created event: {}", event);
            emailService.sendEmail(
                    event.getEmail(),
                    "Welcome to the Library",
                    "Hello " + event.getFullName() + ", your library member account has been created."
            );
        };
    }

    @Bean
    public Consumer<LoanIssuedEvent> loanIssuedConsumer() {
        return event -> log.info("Received loan issued event: {}", event);
    }

    @Bean
    public Consumer<LoanReturnedEvent> loanReturnedConsumer() {
        return event -> log.info("Received loan returned event: {}", event);
    }

    @Bean
    public Consumer<Message<Map<String, Object>>> bookEventsConsumer() {
        return message -> log.info("Received book event: {}", message.getPayload());
    }
}
