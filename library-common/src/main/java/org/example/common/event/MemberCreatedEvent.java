package org.example.common.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Event published when a member is created
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MemberCreatedEvent extends DomainEvent {

    @JsonProperty("fullName")
    private String fullName;

    @JsonProperty("email")
    private String email;

    @JsonProperty("phone")
    private String phone;

    public MemberCreatedEvent(Integer memberId, String fullName, String email, String phone) {
        super("Member", memberId, "CREATED");
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
    }
}
