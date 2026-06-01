package org.example.view.book;

import org.example.controller.BookController;
import org.example.model.entity.Book;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class BookFormView extends JDialog {

    private final BookController bookController;
    private final Book existingBook;

    private JTextField titleField, authorField, isbnField, genreField, dateField, copiesField;

    public BookFormView(Window owner, Book book, BookController bookController) {
        super(owner, book == null ? "Add Book" : "Edit Book", ModalityType.APPLICATION_MODAL);
        this.bookController = bookController;
        this.existingBook = book;
        initUI();
        if (book != null) populateFields(book);
    }

    private void initUI() {
        setSize(400, 340);
        setLocationRelativeTo(getOwner());
        setResizable(false);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        titleField  = addRow(form, gbc, 0, "Title *:");
        authorField = addRow(form, gbc, 1, "Author *:");
        isbnField   = addRow(form, gbc, 2, "ISBN:");
        genreField  = addRow(form, gbc, 3, "Genre:");
        dateField   = addRow(form, gbc, 4, "Published (YYYY-MM-DD):");
        copiesField = addRow(form, gbc, 5, "Total Copies:");
        copiesField.setText("1");

        JButton saveBtn   = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        saveBtn.addActionListener(e -> handleSave());
        cancelBtn.addActionListener(e -> dispose());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private JTextField addRow(JPanel panel, GridBagConstraints gbc, int row, String label) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.3;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        JTextField field = new JTextField(18);
        panel.add(field, gbc);
        return field;
    }

    private void populateFields(Book book) {
        titleField.setText(book.getTitle());
        authorField.setText(book.getAuthor());
        isbnField.setText(book.getIsbn() != null ? book.getIsbn() : "");
        genreField.setText(book.getGenre() != null ? book.getGenre() : "");
        dateField.setText(book.getPublishedDate() != null ? book.getPublishedDate().toString() : "");
        copiesField.setText(String.valueOf(book.getTotalCopies()));
    }

    private void handleSave() {
        try {
            String title  = titleField.getText().trim();
            String author = authorField.getText().trim();
            String isbn   = isbnField.getText().trim();
            String genre  = genreField.getText().trim();
            String dateStr = dateField.getText().trim();
            int copies = Integer.parseInt(copiesField.getText().trim());

            LocalDate date = null;
            if (!dateStr.isEmpty()) date = LocalDate.parse(dateStr);

            if (existingBook == null) {
                Book book = new Book(0, title, author, isbn, genre, date, copies, copies);
                bookController.addBook(book);
            } else {
                existingBook.setTitle(title);
                existingBook.setAuthor(author);
                existingBook.setIsbn(isbn);
                existingBook.setGenre(genre);
                existingBook.setPublishedDate(date);
                existingBook.setTotalCopies(copies);
                bookController.updateBook(existingBook);
            }
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Copies must be a number.", "Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Date must be in YYYY-MM-DD format.", "Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
