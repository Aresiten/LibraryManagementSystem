package org.example.model.event;

import org.example.model.entity.Member;

/**
 * Event fired when a new library member is registered.
 * Listeners can respond by sending welcome emails, initializing records, etc.
 */
public class MemberCreatedEvent extends DomainEvent {

    private final Member member;

    public MemberCreatedEvent(Member member) {
        super("Member", member.getId(), "CREATED");
        this.member = member;
    }

    public Member getMember() {
        return member;
    }
}
