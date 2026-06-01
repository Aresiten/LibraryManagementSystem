package org.example.model.event;

import org.example.model.entity.Book;

public class BookCommandEvent {

    public enum CommandType {
        CREATE,
        UPDATE,
        DELETE
    }

    private CommandType commandType;
    private Book book;
    private int bookId;

    public BookCommandEvent() {
    }

    public BookCommandEvent(CommandType commandType, Book book) {
        this.commandType = commandType;
        this.book = book;
        this.bookId = book != null ? book.getId() : 0;
    }

    public BookCommandEvent(CommandType commandType, int bookId) {
        this.commandType = commandType;
        this.bookId = bookId;
    }

    public CommandType getCommandType() {
        return commandType;
    }

    public void setCommandType(CommandType commandType) {
        this.commandType = commandType;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }
}