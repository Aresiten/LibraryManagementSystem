package org.example.bookservice.service;

import org.example.bookservice.entity.Book;
import org.example.bookservice.repository.BookRepository;
import org.example.common.dto.BookDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.example.bookservice.event.BookEventPublisher;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private BookEventPublisher bookEventPublisher;

    @InjectMocks
    private BookService bookService;

    private BookDTO testBookDTO;
    private Book testBook;

    @BeforeEach
    void setUp() {
        testBookDTO = BookDTO.builder()
                .title("The Hobbit")
                .author("J.R.R. Tolkien")
                .isbn("9780261102217")
                .genre("Fantasy")
                .publishedDate(LocalDate.of(1937, 9, 21))
                .totalCopies(5)
                .build();

        testBook = Book.builder()
                .id(1)
                .title("The Hobbit")
                .author("J.R.R. Tolkien")
                .isbn("9780261102217")
                .genre("Fantasy")
                .publishedDate(LocalDate.of(1937, 9, 21))
                .totalCopies(5)
                .availableCopies(5)
                .build();
    }

    @Test
    void testAddBook() {
        when(bookRepository.save(any(Book.class))).thenReturn(testBook);
        when(bookEventPublisher.publish(any())).thenReturn(true);

        BookDTO result = bookService.addBook(testBookDTO);

        assertNotNull(result);
        assertEquals("The Hobbit", result.getTitle());
        verify(bookRepository, times(1)).save(any(Book.class));
        verify(bookEventPublisher, times(1)).publish(any());
    }

    @Test
    void testGetBook() {
        when(bookRepository.findById(1)).thenReturn(Optional.of(testBook));

        BookDTO result = bookService.getBook(1);

        assertNotNull(result);
        assertEquals("The Hobbit", result.getTitle());
        verify(bookRepository, times(1)).findById(1);
    }

    @Test
    void testUpdateBook() {
        Book updatedBook = testBook;
        updatedBook.setTitle("The Hobbit - Updated");

        when(bookRepository.findById(1)).thenReturn(Optional.of(testBook));
        when(bookRepository.save(any(Book.class))).thenReturn(updatedBook);
        when(bookEventPublisher.publish(any())).thenReturn(true);

        testBookDTO.setTitle("The Hobbit - Updated");
        BookDTO result = bookService.updateBook(1, testBookDTO);

        assertNotNull(result);
        assertEquals("The Hobbit - Updated", result.getTitle());
    }

    @Test
    void testDeleteBook() {
        when(bookRepository.findById(1)).thenReturn(Optional.of(testBook));
        when(bookEventPublisher.publish(any())).thenReturn(true);

        bookService.deleteBook(1);

        verify(bookRepository, times(1)).deleteById(1);
        verify(bookEventPublisher, times(1)).publish(any());
    }

    @Test
    void testDecreaseAvailableCopies() {
        when(bookRepository.findById(1)).thenReturn(Optional.of(testBook));
        when(bookRepository.save(any(Book.class))).thenReturn(testBook);

        bookService.decreaseAvailableCopies(1, 1);

        verify(bookRepository, times(1)).save(any(Book.class));
    }
}
