package org.example.controller;

import org.example.model.entity.Member;
import org.example.model.enums.Role;
import org.example.model.service.MemberService;
import org.example.model.util.SessionContext;

import java.util.List;

public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    public List<Member> getMembers(String searchName) {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        if (searchName == null || searchName.isBlank())
            return memberService.getAllMembers();
        return memberService.searchMembers(searchName);
    }

    public Member getMember(int id) {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        return memberService.getMemberById(id);
    }

    public void addMember(Member member) {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        memberService.addMember(member);
    }

    public void updateMember(Member member) {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        memberService.updateMember(member);
    }

    public void deleteMember(int id) {
        requireRole(Role.ADMINISTRATOR);
        memberService.deleteMember(id);
    }

    private void requireRole(Role... roles) {
        Role current = SessionContext.getInstance().getCurrentUser() != null
                ? SessionContext.getInstance().getCurrentUser().getRole()
                : null;
        for (Role r : roles) {
            if (r == current) return;
        }
        throw new SecurityException("Access denied: insufficient permissions.");
    }
}
