package org.example.model.service.impl;

import org.example.model.entity.Member;
import org.example.model.repository.MemberRepository;
import org.example.model.service.MemberService;

import java.time.LocalDate;
import java.util.List;

public class MemberServiceImpl implements MemberService {

    private final MemberRepository memberRepository;

    public MemberServiceImpl(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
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
