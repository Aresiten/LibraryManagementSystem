package org.example.model.event;

import org.example.model.entity.Loan;

/**
 * Event fired when a loan is issued to a member.
 * Listeners can respond by sending confirmation emails, updating inventory, etc.
 */
public class LoanIssuedEvent extends DomainEvent {

    private final Loan loan;

    public LoanIssuedEvent(Loan loan) {
        super("Loan", loan.getId(), "ISSUED");
        this.loan = loan;
    }

    public Loan getLoan() {
        return loan;
    }
}
