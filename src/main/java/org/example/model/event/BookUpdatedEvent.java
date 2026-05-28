package org.example.model.event;

import org.example.model.entity.Book;

/**
 * Event fired when an existing book is updated.
 * Listeners can respond by updating search indexes, sending audit logs, etc.
 */
public class BookUpdatedEvent extends DomainEvent {

    private final Book oldBook;
    private final Book newBook;

    public BookUpdatedEvent(Book oldBook, Book newBook) {
        super("Book", newBook.getId(), "UPDATED");
        this.oldBook = oldBook;
        this.newBook = newBook;
    }

    public Book getOldBook() {
        return oldBook;
    }

    public Book getNewBook() {
        return newBook;
    }
}
