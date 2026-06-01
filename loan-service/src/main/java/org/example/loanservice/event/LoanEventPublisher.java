package org.example.loanservice.event;

public interface LoanEventPublisher {
    boolean publish(Object event);
}
