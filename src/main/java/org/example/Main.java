package org.example;

import org.example.controller.*;
import org.example.model.repository.impl.*;
import org.example.model.service.impl.*;
import org.example.model.util.SchemaInitializer;
import org.example.model.util.SwaggerUiServer;
import org.example.view.LoginView;
import org.example.view.MainView;

import javax.swing.*;

public class Main {

    private static LoginController  loginController;
    private static BookController   bookController;
    private static MemberController memberController;
    private static LoanController   loanController;
    private static UserController   userController;

    public static void main(String[] args) {
        try {
            SchemaInitializer.initialize();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Could not connect to the database:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        SwaggerUiServer.start();

        BookRepositoryImpl   bookRepo   = new BookRepositoryImpl();
        UserRepositoryImpl   userRepo   = new UserRepositoryImpl();
        MemberRepositoryImpl memberRepo = new MemberRepositoryImpl();
        LoanRepositoryImpl   loanRepo   = new LoanRepositoryImpl();

        BookServiceImpl   bookService   = new BookServiceImpl(bookRepo);
        UserServiceImpl   userService   = new UserServiceImpl(userRepo);
        MemberServiceImpl memberService = new MemberServiceImpl(memberRepo);
        LoanServiceImpl   loanService   = new LoanServiceImpl(loanRepo, bookRepo);

        loginController  = new LoginController(userService);
        bookController   = new BookController(bookService);
        memberController = new MemberController(memberService);
        loanController   = new LoanController(loanService);
        userController   = new UserController(userService);

        MainView.getInstance().setControllers(bookController, memberController, loanController, userController);

        SwingUtilities.invokeLater(Main::showLogin);
    }

    public static void showLogin() {
        MainView.getInstance().setControllers(bookController, memberController, loanController, userController);
        new LoginView(loginController).setVisible(true);
    }
}