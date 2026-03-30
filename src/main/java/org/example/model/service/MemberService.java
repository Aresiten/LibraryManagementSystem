package org.example.model.service;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.model.entity.Member;

import java.util.List;

@Tag(name = "Members", description = "Operations for managing library members")
public interface MemberService {

    @Operation(summary = "Register a new member", description = "Full name and email are required. Registration date defaults to today.")
    void addMember(@Parameter(description = "Member to register") Member member);

    @Operation(summary = "Update an existing member's details")
    void updateMember(@Parameter(description = "Member with updated fields") Member member);

    @Operation(summary = "Delete a member by ID")
    void deleteMember(@Parameter(description = "Member ID") int id);

    @Operation(summary = "Get a member by ID")
    Member getMemberById(@Parameter(description = "Member ID") int id);

    @Operation(summary = "List all members")
    List<Member> getAllMembers();

    @Operation(summary = "Search members by name", description = "Returns members whose full name contains the given keyword.")
    List<Member> searchMembers(@Parameter(description = "Name fragment to search for") String name);
}
