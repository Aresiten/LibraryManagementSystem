package org.example.model.event;

import org.example.model.entity.Loan;

/**
 * Event fired when a loan is returned.
 * Listeners can respond by sending confirmation emails, updating availability, etc.
 */
public class LoanReturnedEvent extends DomainEvent {

    private final Loan loan;

    public LoanReturnedEvent(Loan loan) {
        super("Loan", loan.getId(), "RETURNED");
        this.loan = loan;
    }

    public Loan getLoan() {
        return loan;
    }
}
