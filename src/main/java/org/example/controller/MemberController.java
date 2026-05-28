package org.example.controller;

import org.example.model.entity.Member;
import org.example.model.enums.Role;
import org.example.model.service.ExportService;
import org.example.model.service.MemberService;
import org.example.model.service.export.*;
import org.example.model.util.SessionContext;

import java.util.List;

/**
 * Controller for member management operations.
 * Enforces role-based access control as per Assignment 2 requirements.
 *
 * Role permissions:
 * - VISITOR: No access
 * - LIBRARIAN: Can view, add, edit, search, and export members
 * - ADMINISTRATOR: Full access including deletion
 *
 * Design Pattern: Strategy (for export formats)
 * - Allows selecting export format (JSON, XML, CSV) at runtime
 */
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    /**
     * Get members with optional search
     * Requires: LIBRARIAN or ADMINISTRATOR role
     */
    public List<Member> getMembers(String searchName) {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        if (searchName == null || searchName.isBlank())
            return memberService.getAllMembers();
        return memberService.searchMembers(searchName);
    }

    /**
     * Get a single member by ID
     * Requires: LIBRARIAN or ADMINISTRATOR role
     */
    public Member getMember(int id) {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        return memberService.getMemberById(id);
    }

    /**
     * Add a new member
     * Requires: LIBRARIAN or ADMINISTRATOR role
     * Fires MemberCreatedEvent for notification listeners (welcome email)
     */
    public void addMember(Member member) {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        memberService.addMember(member);
    }

    /**
     * Update an existing member
     * Requires: LIBRARIAN or ADMINISTRATOR role
     */
    public void updateMember(Member member) {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        memberService.updateMember(member);
    }

    /**
     * Delete a member
     * Requires: ADMINISTRATOR role only
     */
    public void deleteMember(int id) {
        requireRole(Role.ADMINISTRATOR);
        memberService.deleteMember(id);
    }

    /**
     * Export members to JSON format
     * Requires: LIBRARIAN or ADMINISTRATOR role
     * @param searchName optional search filter
     * @return path to exported file
     */
    public String exportMembersAsJson(String searchName) {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        List<Member> members = getMembers(searchName);
        return ExportService.exportToFile(members, new JsonExportStrategy<>(), "members_export");
    }

    /**
     * Export members to XML format
     * Requires: LIBRARIAN or ADMINISTRATOR role
     * @param searchName optional search filter
     * @return path to exported file
     */
    public String exportMembersAsXml(String searchName) {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        List<Member> members = getMembers(searchName);
        return ExportService.exportToFile(members, new XmlExportStrategy<>(), "members_export");
    }

    /**
     * Export members to CSV format
     * Requires: LIBRARIAN or ADMINISTRATOR role
     * @param searchName optional search filter
     * @return path to exported file
     */
    public String exportMembersAsCsv(String searchName) {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        List<Member> members = getMembers(searchName);
        return ExportService.exportToFile(members, new CsvExportStrategy<>(), "members_export");
    }

    /**
     * Verify that the current user has one of the required roles
     * @param roles allowed roles for the operation
     * @throws SecurityException if user lacks required role
     */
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
