package org.example.view.book;

import org.example.controller.BookController;
import org.example.model.entity.Book;
import org.example.model.enums.Role;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class BookListView extends JPanel {

    private final BookController bookController;
    private final Role role;

    private JTextField searchField;
    private JComboBox<String> sortCombo;
    private JCheckBox ascendingCheck;
    private JTable table;
    private DefaultTableModel tableModel;

    private static final String[] COLUMNS = {"ID", "Title", "Author", "Genre", "ISBN", "Published", "Available", "Total"};
    private static final String[] SORT_OPTIONS = {"title", "author", "published_date", "genre"};

    public BookListView(BookController bookController, Role role) {
        this.bookController = bookController;
        this.role = role;
        initUI();
        loadBooks();
    }

    private void initUI() {
        setLayout(new BorderLayout(4, 4));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // ── Top: search + sort ──
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        topPanel.add(new JLabel("Search:"));
        searchField = new JTextField(18);
        topPanel.add(searchField);

        topPanel.add(new JLabel("Sort by:"));
        sortCombo = new JComboBox<>(new String[]{"Title", "Author", "Published Date", "Genre"});
        topPanel.add(sortCombo);

        ascendingCheck = new JCheckBox("Ascending", true);
        topPanel.add(ascendingCheck);

        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(e -> loadBooks());
        topPanel.add(searchBtn);

        JButton clearBtn = new JButton("Clear");
        clearBtn.addActionListener(e -> { searchField.setText(""); loadBooks(); });
        topPanel.add(clearBtn);

        add(topPanel, BorderLayout.NORTH);

        // ── Center: table ──
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(6).setMaxWidth(80);
        table.getColumnModel().getColumn(7).setMaxWidth(60);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ── Bottom: action buttons ──
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));

        if (role == Role.LIBRARIAN || role == Role.ADMINISTRATOR) {
            JButton addBtn = new JButton("Add Book");
            addBtn.addActionListener(e -> openAddForm());
            btnPanel.add(addBtn);

            JButton editBtn = new JButton("Edit Book");
            editBtn.addActionListener(e -> openEditForm());
            btnPanel.add(editBtn);
        }

        if (role == Role.ADMINISTRATOR) {
            JButton deleteBtn = new JButton("Delete Book");
            deleteBtn.addActionListener(e -> deleteSelected());
            btnPanel.add(deleteBtn);
        }

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadBooks());
        btnPanel.add(refreshBtn);

        JButton exportBtn = new JButton("Export");
        JPopupMenu exportMenu = new JPopupMenu();

        JMenuItem jsonItem = new JMenuItem("Export as JSON");
        jsonItem.addActionListener(e -> exportBooks("json"));
        exportMenu.add(jsonItem);

        JMenuItem xmlItem = new JMenuItem("Export as XML");
        xmlItem.addActionListener(e -> exportBooks("xml"));
        exportMenu.add(xmlItem);

        JMenuItem csvItem = new JMenuItem("Export as CSV");
        csvItem.addActionListener(e -> exportBooks("csv"));
        exportMenu.add(csvItem);

        exportBtn.addActionListener(e ->
                exportMenu.show(exportBtn, 0, exportBtn.getHeight())
        );

        btnPanel.add(exportBtn);

        add(btnPanel, BorderLayout.SOUTH);
    }

    private void loadBooks() {
        try {
            String keyword = searchField.getText().trim();
            String sortCol = SORT_OPTIONS[sortCombo.getSelectedIndex()];
            boolean asc = ascendingCheck.isSelected();
            List<Book> books = bookController.getBooks(keyword, sortCol, asc);
            populateTable(books);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void populateTable(List<Book> books) {
        tableModel.setRowCount(0);
        for (Book b : books) {
            tableModel.addRow(new Object[]{
                    b.getId(), b.getTitle(), b.getAuthor(), b.getGenre(),
                    b.getIsbn(),
                    b.getPublishedDate() != null ? b.getPublishedDate().toString() : "",
                    b.getAvailableCopies(), b.getTotalCopies()
            });
        }
    }

    private void openAddForm() {
        BookFormView form = new BookFormView(SwingUtilities.getWindowAncestor(this), null, bookController);
        form.setVisible(true);
        loadBooks();
    }

    private void openEditForm() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a book first."); return; }
        int id = (int) tableModel.getValueAt(row, 0);
        Book book = bookController.getBook(id);
        if (book == null) { JOptionPane.showMessageDialog(this, "Book not found."); return; }
        BookFormView form = new BookFormView(SwingUtilities.getWindowAncestor(this), book, bookController);
        form.setVisible(true);
        loadBooks();
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a book first."); return; }
        int id = (int) tableModel.getValueAt(row, 0);
        String title = (String) tableModel.getValueAt(row, 1);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete book '" + title + "'?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                bookController.deleteBook(id);
                loadBooks();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportBooks(String format) {
        try {
            String keyword = searchField.getText().trim();
            String sortCol = SORT_OPTIONS[sortCombo.getSelectedIndex()];
            boolean asc = ascendingCheck.isSelected();

            String path;

            switch (format) {
                case "json":
                    path = bookController.exportBooksAsJson(keyword, sortCol, asc);
                    break;
                case "xml":
                    path = bookController.exportBooksAsXml(keyword, sortCol, asc);
                    break;
                case "csv":
                    path = bookController.exportBooksAsCsv(keyword, sortCol, asc);
                    break;
                default:
                    throw new IllegalArgumentException("Unknown export format: " + format);
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Books exported successfully:\n" + path,
                    "Export Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
