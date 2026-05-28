package org.example.model.service.impl;

import org.example.model.entity.Member;
import org.example.model.event.*;
import org.example.model.repository.MemberRepository;
import org.example.model.service.MemberService;

import java.time.LocalDate;
import java.util.List;

/**
 * Service implementation for member management with event-driven capabilities.
 *
 * Design Pattern: Observer (Event-Driven Architecture)
 * - Fires domain events when members are created
 * - Events are published to RabbitMQ for listeners (NotificationService, etc.)
 *
 * This refactoring supports Assignment 2 requirements:
 * - Emits MemberCreatedEvent
 * - NotificationService listens to these events and sends welcome emails
 */
public class MemberServiceImpl implements MemberService {

    private final MemberRepository memberRepository;
    private final EventPublisher eventPublisher;

    public MemberServiceImpl(MemberRepository memberRepository, EventPublisher eventPublisher) {
        this.memberRepository = memberRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public void addMember(Member member) {
        if (member.getFullName() == null || member.getFullName().isBlank())
            throw new IllegalArgumentException("Member name cannot be empty.");
        if (member.getEmail() == null || member.getEmail().isBlank())
            throw new IllegalArgumentException("Member email cannot be empty.");
        if (member.getRegistrationDate() == null)
            member.setRegistrationDate(LocalDate.now());
        memberRepository.save(member);

        // Publish event for subscribers (email notifications, etc.)
        if (eventPublisher != null) {
            DomainEvent event = new MemberCreatedEvent(member);
            eventPublisher.publish(event);
        }
    }

    @Override
    public void updateMember(Member member) {
        if (member.getFullName() == null || member.getFullName().isBlank())
            throw new IllegalArgumentException("Member name cannot be empty.");
        memberRepository.update(member);
    }

    @Override
    public void deleteMember(int id) {
        memberRepository.delete(id);
    }

    @Override
    public Member getMemberById(int id) {
        return memberRepository.findById(id).orElse(null);
    }

    @Override
    public List<Member> getAllMembers() {
        return memberRepository.findAll();
    }

    @Override
    public List<Member> searchMembers(String name) {
        return memberRepository.findByName(name);
    }
}
