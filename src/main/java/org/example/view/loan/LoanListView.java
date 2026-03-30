package org.example.view.loan;

import org.example.controller.BookController;
import org.example.controller.LoanController;
import org.example.controller.MemberController;
import org.example.model.entity.Loan;
import org.example.model.enums.Role;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class LoanListView extends JPanel {

    private final LoanController loanController;
    private final Role role;

    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> filterCombo;

    private static final String[] COLUMNS = {"ID", "Book", "Member", "Loan Date", "Due Date", "Return Date", "Status"};

    public LoanListView(LoanController loanController, Role role) {
        this.loanController = loanController;
        this.role = role;
        initUI();
        loadLoans();
    }

    private void initUI() {
        setLayout(new BorderLayout(4, 4));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        topPanel.add(new JLabel("Filter:"));
        filterCombo = new JComboBox<>(new String[]{"All Loans", "Active Loans", "Overdue Loans"});
        filterCombo.addActionListener(e -> loadLoans());
        topPanel.add(filterCombo);
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadLoans());
        topPanel.add(refreshBtn);
        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));

        JButton issueBtn = new JButton("Issue Loan");
        issueBtn.addActionListener(e -> openIssueForm());
        btnPanel.add(issueBtn);

        JButton returnBtn = new JButton("Return Book");
        returnBtn.addActionListener(e -> returnSelected());
        btnPanel.add(returnBtn);

        if (role == Role.ADMINISTRATOR) {
            JButton deleteBtn = new JButton("Delete Loan");
            deleteBtn.addActionListener(e -> deleteSelected());
            btnPanel.add(deleteBtn);
        }

        add(btnPanel, BorderLayout.SOUTH);
    }

    private void loadLoans() {
        try {
            List<Loan> loans;
            int idx = filterCombo.getSelectedIndex();
            if (idx == 1)      loans = loanController.getActiveLoans();
            else if (idx == 2) loans = loanController.getOverdueLoans();
            else               loans = loanController.getAllLoans();

            tableModel.setRowCount(0);
            for (Loan l : loans) {
                tableModel.addRow(new Object[]{
                        l.getId(),
                        l.getBookTitle() != null ? l.getBookTitle() : l.getBookId(),
                        l.getMemberName() != null ? l.getMemberName() : l.getMemberId(),
                        l.getLoanDate(), l.getDueDate(),
                        l.getReturnDate() != null ? l.getReturnDate() : "-",
                        l.getStatus()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openIssueForm() {
        // Retrieve controllers from MainView's tabs — passed via constructor
        Window owner = SwingUtilities.getWindowAncestor(this);
        LoanFormView form = new LoanFormView(owner, loanController, null, null);
        form.setVisible(true);
        loadLoans();
    }

    private void returnSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a loan first."); return; }
        int id = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Mark loan #" + id + " as returned?", "Confirm Return", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                loanController.returnBook(id);
                loadLoans();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a loan first."); return; }
        int id = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete loan #" + id + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                loanController.deleteLoan(id);
                loadLoans();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void setControllers(BookController bc, MemberController mc) {
        // Hook for future injection if needed
    }
}
