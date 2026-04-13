import db.DBConnection;
import db.DBInitializer;
import web.WebServer;

import java.io.IOException;

public class Main {
    public static void main(String[] args) {

        // Initialise DB
        try {
            DBInitializer.initialize();
            System.out.println("[Main] Database initialized.");
        } catch (Exception e) {
            System.err.println("Database initialization failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }

        // Start Web Server
        try {
            WebServer.start();
            System.out.println("[Main] MyTicket is live at http://localhost:8081");
        } catch (IOException e) {
            System.err.println("Failed to start web server: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }

        // Shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(DBConnection::closeConnection));

        // Keep JVM alive — the HTTP server runs on non-daemon threads via our executor.
        // Park the main thread indefinitely so the process doesn't exit.
        try {
            Thread.currentThread().join();
        } catch (InterruptedException ignored) {}
    }
}
