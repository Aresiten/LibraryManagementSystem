package org.example.common.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Event published when a loan is returned
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoanReturnedEvent extends DomainEvent {

    @JsonProperty("bookId")
    private Integer bookId;

    @JsonProperty("bookTitle")
    private String bookTitle;

    @JsonProperty("memberId")
    private Integer memberId;

    @JsonProperty("memberName")
    private String memberName;

    public LoanReturnedEvent(Integer loanId, Integer bookId, String bookTitle, Integer memberId, String memberName) {
        super("Loan", loanId, "RETURNED");
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.memberId = memberId;
        this.memberName = memberName;
    }
}
