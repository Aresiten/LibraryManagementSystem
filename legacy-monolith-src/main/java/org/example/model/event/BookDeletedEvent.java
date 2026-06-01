package org.example.model.event;

/**
 * Event fired when a book is deleted from the catalog.
 * Listeners can respond by cleaning up related records, archiving, sending notifications, etc.
 */
public class BookDeletedEvent extends DomainEvent {

    private final String bookTitle;
    private final int deletedById; // User ID who performed the delete

    public BookDeletedEvent(int bookId, String bookTitle, int deletedById) {
        super("Book", bookId, "DELETED");
        this.bookTitle = bookTitle;
        this.deletedById = deletedById;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public int getDeletedById() {
        return deletedById;
    }
}
