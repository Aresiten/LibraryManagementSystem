package org.example.bookservice.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.common.event.DomainEvent;
import org.example.bookservice.entity.Book;

/**
 * Event published when a book is deleted
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookDeletedEvent extends DomainEvent {

    @JsonProperty("bookId")
    private Integer bookId;

    @JsonProperty("title")
    private String title;

    public BookDeletedEvent(Book book) {
        super("Book", book.getId(), "DELETED");
        this.bookId = book.getId();
        this.title = book.getTitle();
    }
}
