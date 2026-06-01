package org.example.bookservice.event;

public interface BookEventPublisher {
    boolean publish(Object event);
}
