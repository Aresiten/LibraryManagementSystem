package org.example;

import org.example.controller.*;
import org.example.model.config.RabbitMQConfig;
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

/**
 * Main application entry point with Assignment 2 enhancements:
 * - Event-driven architecture with RabbitMQ message broker
 * - Domain events for Create, Update, Delete operations
 * - Email notification service
 * - Export service with Strategy pattern (JSON, XML, CSV)
 *
 * Design Patterns implemented:
 * - Singleton: DatabaseConnection, SessionContext, RabbitMQPublisher
 * - Observer: Event-driven communication via RabbitMQ
 * - Strategy: Multiple export formats
 */
public class Main {

    private static LoginController loginController;
    private static BookController bookController;
    private static MemberController memberController;
    private static LoanController loanController;
    private static UserController userController;
    private static EventPublisher eventPublisher;
    private static NotificationService notificationService;

    public static void main(String[] args) {
        try {
            // Initialize database schema
            SchemaInitializer.initialize();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Could not connect to the database:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // Start Swagger UI server for API documentation
        SwaggerUiServer.start();

        // Initialize RabbitMQ infrastructure (exchanges, queues, bindings)
        // Configuration uses environment variables for placeholders
        RabbitMQConfig.initialize();

        // Initialize event publisher (Singleton pattern)
        try {
            eventPublisher = RabbitMQPublisher.getInstance();
            System.out.println("[INFO] Event Publisher initialized");
        } catch (Exception e) {
            System.err.println("[WARN] Could not initialize RabbitMQ Publisher: " + e.getMessage());
            System.err.println("[WARN] Continuing without event publishing");
            eventPublisher = null;
        }

        // Initialize repositories
        BookRepositoryImpl bookRepo = new BookRepositoryImpl();
        UserRepositoryImpl userRepo = new UserRepositoryImpl();
        MemberRepositoryImpl memberRepo = new MemberRepositoryImpl();
        LoanRepositoryImpl loanRepo = new LoanRepositoryImpl();

        // Initialize services with event publisher (dependency injection)
        BookServiceImpl bookService = new BookServiceImpl(bookRepo, eventPublisher);
        UserServiceImpl userService = new UserServiceImpl(userRepo);
        MemberServiceImpl memberService = new MemberServiceImpl(memberRepo, eventPublisher);
        LoanServiceImpl loanService = new LoanServiceImpl(loanRepo, bookRepo, eventPublisher);

        // Initialize notification service listener
        notificationService = new EmailNotificationListener();
        notificationService.startListening();
        System.out.println("[INFO] Notification Service started");

        // Initialize controllers
        loginController = new LoginController(userService);
        bookController = new BookController(bookService);
        memberController = new MemberController(memberService);
        loanController = new LoanController(loanService);
        userController = new UserController(userService);

        // Set up UI
        MainView.getInstance().setControllers(bookController, memberController, loanController, userController);

        // Add shutdown hook to cleanup resources
        Runtime.getRuntime().addShutdownHook(new Thread(Main::shutdown));

        SwingUtilities.invokeLater(Main::showLogin);
    }

    public static void showLogin() {
        MainView.getInstance().setControllers(bookController, memberController, loanController, userController);
        new LoginView(loginController).setVisible(true);
    }

    /**
     * Cleanup resources on application shutdown
     */
    private static void shutdown() {
        System.out.println("[INFO] Shutting down application...");

        if (notificationService != null) {
            notificationService.stopListening();
        }

        if (eventPublisher != null) {
            eventPublisher.close();
        }

        System.out.println("[INFO] Shutdown complete");
    }
}