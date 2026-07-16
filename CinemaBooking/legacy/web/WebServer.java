package web;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import db.DBConnection;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.*;
import java.util.*;

public class WebServer {

    private static final int PORT = 8081;
    private static final Gson gson = new Gson();

    public static void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);

        server.createContext("/", new StaticHandler());
        server.createContext("/api/login",    new LoginHandler());
        server.createContext("/api/register", new RegisterHandler());
        server.createContext("/api/movies",   new MoviesHandler());
        server.createContext("/api/shows",    new ShowsHandler());
        server.createContext("/api/seats",    new SeatsHandler());
        server.createContext("/api/book",     new BookingHandler());
        server.createContext("/api/mybookings", new MyBookingsHandler());
        server.createContext("/api/lock_seat",  new LockSeatHandler());
        server.createContext("/api/unlock_seat", new UnlockSeatHandler());
        server.createContext("/api/admin/stats", new AdminStatsHandler());

        server.setExecutor(java.util.concurrent.Executors.newFixedThreadPool(10));
        server.start();
        int assignedPort = server.getAddress().getPort();
        System.out.println("[Web] CineSync server started at http://localhost:" + assignedPort);
        try {
            java.awt.Desktop.getDesktop().browse(new java.net.URI("http://localhost:" + assignedPort));
        } catch(Exception e) {
            System.out.println("Could not launch browser automatically. Please open http://localhost:" + assignedPort);
        }
    }

    // ── Static File Handler ──────────────────────────────────────────────────
    static class StaticHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            String path = ex.getRequestURI().getPath();
            if (path.equals("/")) path = "/index.html";
            File file = new File("web" + path);
            if (!file.exists()) {
                sendText(ex, "404 Not Found", 404);
                return;
            }
            String ct = "text/html";
            if (path.endsWith(".css")) ct = "text/css";
            if (path.endsWith(".js"))  ct = "application/javascript";
            if (path.endsWith(".png")) ct = "image/png";
            if (path.endsWith(".ico")) ct = "image/x-icon";
            ex.getResponseHeaders().set("Content-Type", ct);
            ex.sendResponseHeaders(200, file.length());
            Files.copy(file.toPath(), ex.getResponseBody());
            ex.getResponseBody().close();
        }
    }

    // ── Auth: Login ──────────────────────────────────────────────────────────
    static class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            addCORS(ex);
            if (handleOptions(ex)) return;
            if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) { sendJSON(ex, err("Method not allowed"), 405); return; }

            Map<String, String> data = gson.fromJson(body(ex), Map.class);
            String username = data.get("username");
            String password = data.get("password");

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE username=? AND password=?")) {
                ps.setString(1, username);
                ps.setString(2, password);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    Map<String, Object> user = new HashMap<>();
                    user.put("user_id",  rs.getInt("user_id"));
                    user.put("username", rs.getString("username"));
                    user.put("email",    rs.getString("email"));
                    user.put("role",     rs.getString("role"));
                    user.put("cyber_credits", rs.getInt("cyber_credits"));
                    sendJSON(ex, gson.toJson(user), 200);
                } else {
                    sendJSON(ex, err("Invalid username or password"), 401);
                }
            } catch (SQLException e) {
                sendJSON(ex, err(e.getMessage()), 500);
            }
        }
    }

    // ── Auth: Register ───────────────────────────────────────────────────────
    static class RegisterHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            addCORS(ex);
            if (handleOptions(ex)) return;
            if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) { sendJSON(ex, err("Method not allowed"), 405); return; }

            Map<String, String> data = gson.fromJson(body(ex), Map.class);
            String username = data.get("username");
            String email    = data.get("email");
            String password = data.get("password");

            if (username == null || username.isEmpty() || password == null || password.length() < 4) {
                sendJSON(ex, err("Username and password (min 4 chars) are required"), 400);
                return;
            }

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO users(username,email,password,role) VALUES(?,?,?,'user')",
                     Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, username);
                ps.setString(2, email != null ? email : "");
                ps.setString(3, password);
                ps.executeUpdate();
                ResultSet keys = ps.getGeneratedKeys();
                keys.next();
                Map<String, Object> user = new HashMap<>();
                user.put("user_id",  keys.getInt(1));
                user.put("username", username);
                user.put("email",    email);
                user.put("role",     "user");
                user.put("cyber_credits", 0);
                sendJSON(ex, gson.toJson(user), 201);
            } catch (SQLException e) {
                if (e.getMessage().contains("Duplicate")) {
                    sendJSON(ex, err("Username already taken"), 409);
                } else {
                    sendJSON(ex, err(e.getMessage()), 500);
                }
            }
        }
    }

    // ── Movies ───────────────────────────────────────────────────────────────
    static class MoviesHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            addCORS(ex);
            if (handleOptions(ex)) return;
            List<Map<String, Object>> movies = new ArrayList<>();
            try (Connection conn = DBConnection.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT * FROM movies ORDER BY title")) {
                while (rs.next()) {
                    Map<String, Object> m = new HashMap<>();
                    m.put("movie_id",    rs.getInt("movie_id"));
                    m.put("title",       rs.getString("title"));
                    m.put("genre",       rs.getString("genre"));
                    m.put("duration",    rs.getInt("duration"));
                    m.put("language",    rs.getString("language"));
                    m.put("rating",      rs.getString("rating"));
                    m.put("description", rs.getString("description"));
                    m.put("poster_url",  rs.getString("poster_url"));
                    m.put("trailer_id",  rs.getString("trailer_id"));
                    movies.add(m);
                }
                sendJSON(ex, gson.toJson(movies), 200);
            } catch (SQLException e) {
                sendJSON(ex, err(e.getMessage()), 500);
            }
        }
    }

    // ── Shows ─────────────────────────────────────────────────────────────────
    static class ShowsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            addCORS(ex);
            if (handleOptions(ex)) return;
            Map<String, String> params = parseQuery(ex.getRequestURI().getQuery());
            if (!params.containsKey("movie_id")) { sendJSON(ex, err("movie_id required"), 400); return; }
            int movieId = Integer.parseInt(params.get("movie_id"));
            List<Map<String, Object>> shows = new ArrayList<>();
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                     "SELECT s.*, (SELECT COUNT(*) FROM seats WHERE show_id=s.show_id AND is_booked=true) as booked_seats FROM shows s WHERE movie_id=? ORDER BY show_date, show_time")) {
                ps.setInt(1, movieId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    Map<String, Object> s = new HashMap<>();
                    s.put("show_id",      rs.getInt("show_id"));
                    s.put("show_date",    rs.getDate("show_date").toString());
                    
                    String showTime = rs.getString("show_time");
                    s.put("show_time", showTime);
                    s.put("screen",       rs.getString("screen"));
                    s.put("theatre_name", rs.getString("theatre_name"));
                    
                    double basePrice = rs.getDouble("price");
                    int booked = rs.getInt("booked_seats");
                    int total  = rs.getInt("total_seats");
                    if (showTime.contains("10:00 AM")) basePrice *= 0.8;
                    else if (showTime.contains("09:00 PM")) basePrice *= 1.15;
                    if (total > 0 && ((double)booked / total) >= 0.8) basePrice *= 1.20;
                    
                    s.put("price",        Math.round(basePrice));
                    shows.add(s);
                }
                sendJSON(ex, gson.toJson(shows), 200);
            } catch (Exception e) {
                sendJSON(ex, err(e.getMessage()), 500);
            }
        }
    }

    // ── Seats ─────────────────────────────────────────────────────────────────
    static class SeatsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            addCORS(ex);
            if (handleOptions(ex)) return;
            Map<String, String> params = parseQuery(ex.getRequestURI().getQuery());
            if (!params.containsKey("show_id")) { sendJSON(ex, err("show_id required"), 400); return; }
            int showId = Integer.parseInt(params.get("show_id"));
            List<Map<String, Object>> seats = new ArrayList<>();
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                     "SELECT *, CASE WHEN locked_user_id IS NOT NULL AND TIMESTAMPDIFF(MINUTE, lock_time, NOW()) <= 2 THEN true ELSE false END AS is_locked FROM seats WHERE show_id=? ORDER BY seat_number")) {
                ps.setInt(1, showId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    Map<String, Object> s = new HashMap<>();
                    s.put("seat_id",     rs.getInt("seat_id"));
                    s.put("seat_number", rs.getString("seat_number"));
                    s.put("is_booked",   rs.getBoolean("is_booked"));
                    s.put("is_locked",   rs.getBoolean("is_locked"));
                    s.put("locked_user_id", rs.getInt("locked_user_id"));
                    seats.add(s);
                }
                sendJSON(ex, gson.toJson(seats), 200);
            } catch (Exception e) {
                sendJSON(ex, err(e.getMessage()), 500);
            }
        }
    }

    // ── Book ─────────────────────────────────────────────────────────────────
    static class BookingHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            addCORS(ex);
            if (handleOptions(ex)) return;
            if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) { sendJSON(ex, err("Method not allowed"), 405); return; }

            Map<String, Object> data = gson.fromJson(body(ex), Map.class);
            if (data.get("user_id") == null) { sendJSON(ex, err("Please sign in to book tickets"), 401); return; }

            int    userId       = ((Double) data.get("user_id")).intValue();
            int    showId       = ((Double) data.get("show_id")).intValue();
            String seatNumbers  = (String)  data.get("seat_numbers");
            double totalPrice   = (Double)  data.get("total_price");
            int    creditsUsed  = data.containsKey("credits_used") ? ((Double) data.get("credits_used")).intValue() : 0;
            int    creditsEarned = (int) ((totalPrice - creditsUsed) * 0.05);

            try (Connection conn = DBConnection.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    String[] seats = seatNumbers.split(",");
                    PreparedStatement upd = conn.prepareStatement(
                        "UPDATE seats SET is_booked=true, locked_user_id=NULL WHERE show_id=? AND seat_number=? AND is_booked=false AND (locked_user_id IS NULL OR locked_user_id=? OR TIMESTAMPDIFF(MINUTE, lock_time, NOW()) > 2)");
                    for (String seat : seats) {
                        upd.setInt(1, showId); upd.setString(2, seat.trim()); upd.setInt(3, userId);
                        int affected = upd.executeUpdate();
                        if (affected == 0) throw new Exception("Seat " + seat + " is no longer available or is blocked by another user.");
                    }
                    PreparedStatement ins = conn.prepareStatement(
                        "INSERT INTO bookings(user_id,show_id,seat_numbers,total_price) VALUES(?,?,?,?)");
                    ins.setInt(1, userId); ins.setInt(2, showId);
                    ins.setString(3, seatNumbers); ins.setDouble(4, totalPrice - creditsUsed);
                    ins.executeUpdate();
                    
                    PreparedStatement updUser = conn.prepareStatement(
                        "UPDATE users SET cyber_credits = cyber_credits - ? + ? WHERE user_id = ?");
                    updUser.setInt(1, creditsUsed);
                    updUser.setInt(2, creditsEarned);
                    updUser.setInt(3, userId);
                    updUser.executeUpdate();

                    conn.commit();
                    sendJSON(ex, "{\"status\":\"success\",\"credits_earned\":" + creditsEarned + "}", 200);
                } catch (Exception e) { conn.rollback(); throw e; }
            } catch (Exception e) {
                sendJSON(ex, err(e.getMessage()), 500);
            }
        }
    }

    // ── My Bookings ────────────────────────────────────────────────────────
    static class MyBookingsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            addCORS(ex);
            if (handleOptions(ex)) return;
            Map<String, String> params = parseQuery(ex.getRequestURI().getQuery());
            int userId = Integer.parseInt(params.getOrDefault("user_id", "0"));
            List<Map<String, Object>> list = new ArrayList<>();
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                     "SELECT b.*, m.title, s.show_date, s.show_time, s.theatre_name, s.screen " +
                     "FROM bookings b " +
                     "JOIN shows s ON b.show_id = s.show_id " +
                     "JOIN movies m ON s.movie_id = m.movie_id " +
                     "WHERE b.user_id=? ORDER BY b.booked_at DESC")) {
                ps.setInt(1, userId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    Map<String, Object> b = new HashMap<>();
                    b.put("booking_id",   rs.getInt("booking_id"));
                    b.put("title",        rs.getString("title"));
                    b.put("show_date",    rs.getDate("show_date").toString());
                    b.put("show_time",    rs.getString("show_time"));
                    b.put("theatre_name", rs.getString("theatre_name"));
                    b.put("screen",       rs.getString("screen"));
                    b.put("seat_numbers", rs.getString("seat_numbers"));
                    b.put("total_price",  rs.getDouble("total_price"));
                    b.put("status",       rs.getString("status"));
                    list.add(b);
                }
                sendJSON(ex, gson.toJson(list), 200);
            } catch (Exception e) {
                sendJSON(ex, err(e.getMessage()), 500);
            }
        }
    }

    // ── Seat Locks ──────────────────────────────────────────────────────────
    static class LockSeatHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            addCORS(ex);
            if (handleOptions(ex)) return;
            if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) return;

            Map<String, Object> data = gson.fromJson(body(ex), Map.class);
            if (data.get("user_id") == null) { sendJSON(ex, err("Auth required"), 401); return; }
            int showId = ((Double) data.get("show_id")).intValue();
            int userId = ((Double) data.get("user_id")).intValue();
            String seat = (String) data.get("seat_number");

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                 "UPDATE seats SET locked_user_id=?, lock_time=CURRENT_TIMESTAMP " +
                 "WHERE show_id=? AND seat_number=? AND is_booked=false AND " +
                 "(locked_user_id IS NULL OR locked_user_id=? OR TIMESTAMPDIFF(MINUTE, lock_time, NOW()) > 2)")) {
                ps.setInt(1, userId); ps.setInt(2, showId); ps.setString(3, seat); ps.setInt(4, userId);
                int updated = ps.executeUpdate();
                if (updated > 0) sendJSON(ex, "{\"status\":\"locked\"}", 200);
                else sendJSON(ex, err("Seat locked by another user"), 409);
            } catch (Exception e) { sendJSON(ex, err(e.getMessage()), 500); }
        }
    }

    static class UnlockSeatHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            addCORS(ex);
            if (handleOptions(ex)) return;
            if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) return;
            
            Map<String, Object> data = gson.fromJson(body(ex), Map.class);
            int showId = ((Double) data.get("show_id")).intValue();
            int userId = ((Double) data.get("user_id")).intValue();
            String seat = (String) data.get("seat_number");
            
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                 "UPDATE seats SET locked_user_id=NULL WHERE show_id=? AND seat_number=? AND locked_user_id=?")) {
                ps.setInt(1, showId); ps.setString(2, seat); ps.setInt(3, userId);
                ps.executeUpdate();
                sendJSON(ex, "{\"status\":\"unlocked\"}", 200);
            } catch (Exception e) { sendJSON(ex, err(e.getMessage()), 500); }
        }
    }

    // ── Admin Dashboard ────────────────────────────────────────────────────────
    static class AdminStatsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            addCORS(ex);
            if (handleOptions(ex)) return;
            Map<String, Object> stats = new HashMap<>();
            try (Connection conn = DBConnection.getConnection()) {
                try (Statement stmt1 = conn.createStatement();
                     ResultSet r1 = stmt1.executeQuery("SELECT SUM(total_price) as rev, COUNT(booking_id) as bks FROM bookings")) {
                    if (r1.next()) {
                        stats.put("total_revenue", r1.getDouble("rev"));
                        stats.put("total_bookings", r1.getInt("bks"));
                    }
                }
                
                try (Statement stmt2 = conn.createStatement();
                     ResultSet r2 = stmt2.executeQuery("SELECT COUNT(user_id) as users, SUM(cyber_credits) as cred FROM users")) {
                    if (r2.next()) {
                        stats.put("total_users", r2.getInt("users"));
                        stats.put("total_credits", r2.getInt("cred"));
                    }
                }
                
                List<Map<String, Object>> theatres = new ArrayList<>();
                try (Statement stmt3 = conn.createStatement();
                     ResultSet r3 = stmt3.executeQuery(
                         "SELECT s.theatre_name, COUNT(b.booking_id) as c FROM bookings b JOIN shows s ON b.show_id=s.show_id GROUP BY s.theatre_name ORDER BY c DESC LIMIT 4")) {
                    while (r3.next()) {
                        Map<String, Object> t = new HashMap<>();
                        t.put("name", r3.getString("theatre_name"));
                        t.put("count", r3.getInt("c"));
                        theatres.add(t);
                    }
                }
                stats.put("top_theatres", theatres);
                sendJSON(ex, gson.toJson(stats), 200);
            } catch (Exception e) {
                sendJSON(ex, err(e.getMessage()), 500);
            }
        }
    }

    // ── Utilities ─────────────────────────────────────────────────────────────
    private static void addCORS(HttpExchange ex) {
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
    }

    private static boolean handleOptions(HttpExchange ex) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
            ex.sendResponseHeaders(204, -1); return true;
        }
        return false;
    }

    private static void sendJSON(HttpExchange ex, String json, int code) throws IOException {
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        byte[] b = json.getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(code, b.length);
        ex.getResponseBody().write(b);
        ex.getResponseBody().close();
    }

    private static void sendText(HttpExchange ex, String text, int code) throws IOException {
        byte[] b = text.getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(code, b.length);
        ex.getResponseBody().write(b);
        ex.getResponseBody().close();
    }

    private static String body(HttpExchange ex) throws IOException {
        return new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    private static String err(String msg) {
        return "{\"error\":\"" + msg.replace("\"", "'") + "\"}";
    }

    private static Map<String, String> parseQuery(String query) {
        Map<String, String> result = new HashMap<>();
        if (query == null) return result;
        for (String p : query.split("&")) {
            String[] e = p.split("=", 2);
            if (e.length == 2) result.put(e[0], URLDecoder.decode(e[1], StandardCharsets.UTF_8));
        }
        return result;
    }
}
