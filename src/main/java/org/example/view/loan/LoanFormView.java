package org.example.view.loan;

import org.example.controller.LoanController;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class LoanFormView extends JDialog {

    private final LoanController loanController;

    private JTextField bookIdField, memberIdField, dueDateField;

    public LoanFormView(Window owner, LoanController loanController,
                        Object unusedBc, Object unusedMc) {
        super(owner, "Issue Loan", ModalityType.APPLICATION_MODAL);
        this.loanController = loanController;
        initUI();
    }

    private void initUI() {
        setSize(380, 240);
        setLocationRelativeTo(getOwner());
        setResizable(false);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        bookIdField   = addRow(form, gbc, 0, "Book ID *:");
        memberIdField = addRow(form, gbc, 1, "Member ID *:");
        dueDateField  = addRow(form, gbc, 2, "Due Date (YYYY-MM-DD) *:");
        dueDateField.setText(LocalDate.now().plusDays(14).toString());

        JButton saveBtn   = new JButton("Issue");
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
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.4;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 0.6;
        JTextField field = new JTextField(12);
        panel.add(field, gbc);
        return field;
    }

    private void handleSave() {
        try {
            int bookId   = Integer.parseInt(bookIdField.getText().trim());
            int memberId = Integer.parseInt(memberIdField.getText().trim());
            LocalDate due = LocalDate.parse(dueDateField.getText().trim());
            loanController.issueLoan(bookId, memberId, due);
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Book ID and Member ID must be numbers.", "Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Due date must be YYYY-MM-DD.", "Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
