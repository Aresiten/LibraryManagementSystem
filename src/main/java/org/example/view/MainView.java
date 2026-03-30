package org.example.view;

import org.example.controller.BookController;
import org.example.controller.LoanController;
import org.example.controller.MemberController;
import org.example.controller.UserController;
import org.example.model.enums.Role;
import org.example.model.util.SessionContext;
import org.example.view.book.BookListView;
import org.example.view.loan.LoanListView;
import org.example.view.member.MemberListView;
import org.example.view.user.UserListView;

import javax.swing.*;
import java.awt.*;

public class MainView extends JFrame {

    private static MainView instance;

    private BookController bookController;
    private MemberController memberController;
    private LoanController loanController;
    private UserController userController;

    private JTabbedPane tabbedPane;

    private MainView() {
        initUI();
    }

    public static MainView getInstance() {
        if (instance == null) instance = new MainView();
        return instance;
    }

    public void setControllers(BookController bc, MemberController mc,
                               LoanController lc, UserController uc) {
        this.bookController = bc;
        this.memberController = mc;
        this.loanController = lc;
        this.userController = uc;
    }

    private void initUI() {
        setTitle("Library Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 620);
        setLocationRelativeTo(null);

        tabbedPane = new JTabbedPane();
        add(tabbedPane, BorderLayout.CENTER);

        JMenuBar menuBar = new JMenuBar();
        JMenu accountMenu = new JMenu("Account");
        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.addActionListener(e -> logout());
        accountMenu.add(logoutItem);
        menuBar.add(accountMenu);
        setJMenuBar(menuBar);
    }

    public void refresh() {
        tabbedPane.removeAll();
        Role role = SessionContext.getInstance().getCurrentUser() != null
                ? SessionContext.getInstance().getCurrentUser().getRole()
                : Role.VISITOR;

        String roleLabel = role == Role.VISITOR ? "Visitor"
                : SessionContext.getInstance().getCurrentUser().getUsername() + " (" + role + ")";
        setTitle("Library Management System  –  " + roleLabel);

        if (bookController != null)
            tabbedPane.addTab("Books", new BookListView(bookController, role));

        if (role == Role.LIBRARIAN || role == Role.ADMINISTRATOR) {
            if (memberController != null)
                tabbedPane.addTab("Members", new MemberListView(memberController, role));
            if (loanController != null)
                tabbedPane.addTab("Loans", new LoanListView(loanController, role));
        }

        if (role == Role.ADMINISTRATOR && userController != null)
            tabbedPane.addTab("Users", new UserListView(userController));

        revalidate();
        repaint();
    }

    private void logout() {
        SessionContext.getInstance().logout();
        dispose();
        instance = null;
        SwingUtilities.invokeLater(org.example.Main::showLogin);
    }
}
