package org.example.memberservice.event;

public interface MemberEventPublisher {
    boolean publish(Object event);
}
