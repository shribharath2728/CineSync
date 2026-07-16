package db;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class DBConnection {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/cinema_booking?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASS = "shri28"; // Set your MySQL password here

    private static final int POOL_SIZE = 10;
    private static final BlockingQueue<Connection> pool = new LinkedBlockingQueue<>(POOL_SIZE);

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            for (int i = 0; i < POOL_SIZE; i++) {
                Connection physicalConn = DriverManager.getConnection(DB_URL, USER, PASS);
                physicalConn.setAutoCommit(true);
                pool.offer(physicalConn);
            }
            System.out.println("[DEBUG] Database connection pool initialized with " + POOL_SIZE + " connections.");
        } catch (Exception e) {
            System.err.println("Failed to initialize database connection pool: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        try {
            Connection physicalConn = pool.take(); // Blocks until a connection is available
            if (physicalConn.isClosed()) {
                physicalConn = DriverManager.getConnection(DB_URL, USER, PASS);
                physicalConn.setAutoCommit(true);
            }
            final Connection finalConn = physicalConn;
            
            return (Connection) Proxy.newProxyInstance(
                DBConnection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                        if (method.getName().equals("close")) {
                            if (!finalConn.isClosed()) {
                                finalConn.setAutoCommit(true);
                                pool.offer(finalConn);
                            }
                            return null;
                        }
                        return method.invoke(finalConn, args);
                    }
                }
            );
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SQLException("Thread interrupted while waiting for database connection", e);
        }
    }

    public static void closeConnection() {
        Connection conn;
        while ((conn = pool.poll()) != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("Error closing pooled connection: " + e.getMessage());
            }
        }
        System.out.println("[DEBUG] Database connection pool closed.");
    }
}
