package org.example;

import org.example.controller.*;
import org.example.model.config.RabbitMQConfig;
import org.example.model.event.BookCommandConsumer;
import org.example.model.event.EventPublisher;
import org.example.model.event.RabbitMQPublisher;
import org.example.model.repository.impl.*;
import org.example.model.service.NotificationService;
import org.example.model.service.impl.*;
import org.example.model.util.SchemaInitializer;
import org.example.model.util.SwaggerUiServer;
import org.example.view.LoginView;
import org.example.view.MainView;

import javax.swing.*;

public class Main {

    private static LoginController loginController;
    private static BookController bookController;
    private static MemberController memberController;
    private static LoanController loanController;
    private static UserController userController;

    private static EventPublisher eventPublisher;
    private static NotificationService notificationService;
    private static BookCommandConsumer bookCommandConsumer;

    public static void main(String[] args) {
        try {
            SchemaInitializer.initialize();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Could not connect to the database:\n" + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        SwaggerUiServer.start();

        RabbitMQConfig.initialize();

        try {
            eventPublisher = RabbitMQPublisher.getInstance();
            System.out.println("[INFO] Event Publisher initialized");
        } catch (Exception e) {
            System.err.println("[WARN] Could not initialize RabbitMQ Publisher: " + e.getMessage());
            System.err.println("[WARN] Continuing without event publishing");
            eventPublisher = null;
        }

        BookRepositoryImpl bookRepo = new BookRepositoryImpl();
        UserRepositoryImpl userRepo = new UserRepositoryImpl();
        MemberRepositoryImpl memberRepo = new MemberRepositoryImpl();
        LoanRepositoryImpl loanRepo = new LoanRepositoryImpl();

        if (eventPublisher != null) {
            try {
                bookCommandConsumer = new BookCommandConsumer(bookRepo, eventPublisher);
                bookCommandConsumer.start();
                System.out.println("[INFO] Book Command Consumer started");
            } catch (Exception e) {
                System.err.println("[WARN] Could not start Book Command Consumer: " + e.getMessage());
                e.printStackTrace();
            }
        }

        BookServiceImpl bookService = new BookServiceImpl(bookRepo, eventPublisher);
        UserServiceImpl userService = new UserServiceImpl(userRepo);
        MemberServiceImpl memberService = new MemberServiceImpl(memberRepo, eventPublisher);
        LoanServiceImpl loanService = new LoanServiceImpl(loanRepo, bookRepo, eventPublisher);

        notificationService = new EmailNotificationListener();
        notificationService.startListening();
        System.out.println("[INFO] Notification Service started");

        loginController = new LoginController(userService);
        bookController = new BookController(bookService);
        memberController = new MemberController(memberService);
        loanController = new LoanController(loanService);
        userController = new UserController(userService);

        MainView.getInstance().setControllers(
                bookController,
                memberController,
                loanController,
                userController
        );

        Runtime.getRuntime().addShutdownHook(new Thread(Main::shutdown));

        SwingUtilities.invokeLater(Main::showLogin);
    }

    public static void showLogin() {
        MainView.getInstance().setControllers(
                bookController,
                memberController,
                loanController,
                userController
        );

        new LoginView(loginController).setVisible(true);
    }

    private static void shutdown() {
        System.out.println("[INFO] Shutting down application...");

        if (bookCommandConsumer != null) {
            bookCommandConsumer.close();
        }

        if (notificationService != null) {
            notificationService.stopListening();
        }

        if (eventPublisher != null) {
            eventPublisher.close();
        }

        System.out.println("[INFO] Shutdown complete");
    }
}