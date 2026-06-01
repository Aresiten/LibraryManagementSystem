package org.example.bookservice.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.common.event.DomainEvent;
import org.example.bookservice.entity.Book;

/**
 * Event published when a book is updated
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookUpdatedEvent extends DomainEvent {

    @JsonProperty("bookId")
    private Integer bookId;

    @JsonProperty("title")
    private String title;

    @JsonProperty("oldTitle")
    private String oldTitle;

    @JsonProperty("totalCopies")
    private Integer totalCopies;

    public BookUpdatedEvent(Book oldBook, Book newBook) {
        super("Book", newBook.getId(), "UPDATED");
        this.bookId = newBook.getId();
        this.title = newBook.getTitle();
        this.oldTitle = oldBook.getTitle();
        this.totalCopies = newBook.getTotalCopies();
    }
}
