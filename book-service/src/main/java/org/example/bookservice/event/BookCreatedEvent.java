package org.example.bookservice.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.common.event.DomainEvent;
import org.example.bookservice.entity.Book;

/**
 * Event published when a book is created
 * Consumed by: Notification Service, Loan Service, Export Service
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookCreatedEvent extends DomainEvent {

    @JsonProperty("bookId")
    private Integer bookId;

    @JsonProperty("title")
    private String title;

    @JsonProperty("author")
    private String author;

    @JsonProperty("isbn")
    private String isbn;

    @JsonProperty("genre")
    private String genre;

    @JsonProperty("totalCopies")
    private Integer totalCopies;

    public BookCreatedEvent(Book book) {
        super("Book", book.getId(), "CREATED");
        this.bookId = book.getId();
        this.title = book.getTitle();
        this.author = book.getAuthor();
        this.isbn = book.getIsbn();
        this.genre = book.getGenre();
        this.totalCopies = book.getTotalCopies();
    }
}
