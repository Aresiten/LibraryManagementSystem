package org.example.model.repository;

import org.example.model.entity.Book;

import java.util.List;

public interface BookRepository {

    void save(Book book);
    void update(Book book);
    void delete(int id);
    Book findById(int id);
    List<Book> findAll();
    List<Book> findByTitle(String title);
    List<Book> findByAuthor(String author);
    List<Book> findByGenre(String genre);

    /**
     * Returns books filtered by keyword (title or author) and sorted.
     * @param keyword    search term (empty = all)
     * @param sortColumn column name: "title", "author", "published_date"
     * @param ascending  true = ASC, false = DESC
     */
    List<Book> search(String keyword, String sortColumn, boolean ascending);
}
