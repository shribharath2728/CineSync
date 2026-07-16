package db;

import java.sql.*;
import java.time.LocalDate;

public class DBInitializer {

    // Chennai theatres assigned per movie index
    private static final String[] THEATRES = {
        "AGS Cinemas, Vadapalani",
        "PVR Skywalk, Ambattur",
        "INOX Grand Mall, Perambur",
        "SPI Palazzo, Anna Nagar",
        "Rohini Silver Screens, Koyambedu",
        "Sri Murugan Cinemas, T. Nagar",
        "Vettri Cinemas, Choolaimedu",
        "Kasi Theatre, Ashok Nagar",
        "Woodlands Theatre, Royapettah",
        "Devi Paradise, Velachery",
        "JSK Film Corporation, Nungambakkam",
        "Sathyam Cinemas, S. P. Road",
        "IMAX at Escape, Express Avenue",
        "Ve.Ra. Cinemas, Porur",
        "Liberty Cinema, Arumbakkam",
        "Albert Theatre, Egmore",
        "Abirami Mega Mall, Poonamallee",
        "Vijaya Galaxy, Virugambakkam",
        "Big Cinemas, Mylapore",
        "The Cinema, OMR"
    };

    public static void initialize() {
        try {
            Connection conn = DBConnection.getConnection();
            dropAndRecreate(conn);
            seedData(conn);
            System.out.println("[DB] Database initialized successfully.");
        } catch (SQLException e) {
            System.err.println("[DB] Initialization error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void dropAndRecreate(Connection conn) throws SQLException {
        Statement stmt = conn.createStatement();
        stmt.execute("SET FOREIGN_KEY_CHECKS = 0");
        // Drop in FK order
        stmt.execute("DROP TABLE IF EXISTS bookings");
        stmt.execute("DROP TABLE IF EXISTS seats");
        stmt.execute("DROP TABLE IF EXISTS shows");
        stmt.execute("DROP TABLE IF EXISTS movies");
        stmt.execute("DROP TABLE IF EXISTS users");
        System.out.println("[DB] Old tables dropped.");

        // Users (with email for Sign Up)
        stmt.execute(
            "CREATE TABLE users (" +
            "  user_id  BIGINT PRIMARY KEY AUTO_INCREMENT," +
            "  username VARCHAR(50) UNIQUE NOT NULL," +
            "  email    VARCHAR(100)," +
            "  password VARCHAR(100) NOT NULL," +
            "  role     VARCHAR(10) DEFAULT 'user'," +
            "  cyber_credits INT DEFAULT 0" +
            ")"
        );

        // Movies (with poster_url)
        stmt.execute(
            "CREATE TABLE movies (" +
            "  movie_id    BIGINT PRIMARY KEY AUTO_INCREMENT," +
            "  title       VARCHAR(100) NOT NULL," +
            "  genre       VARCHAR(60)," +
            "  duration    INT," +
            "  language    VARCHAR(30)," +
            "  rating      VARCHAR(15)," +
            "  description TEXT," +
            "  poster_url  VARCHAR(300)," +
            "  trailer_id  VARCHAR(50)" +
            ")"
        );

        // Shows (with theatre_name)
        stmt.execute(
            "CREATE TABLE shows (" +
            "  show_id      BIGINT PRIMARY KEY AUTO_INCREMENT," +
            "  movie_id     BIGINT," +
            "  show_date    DATE NOT NULL," +
            "  show_time    VARCHAR(20) NOT NULL," +
            "  screen       VARCHAR(30) DEFAULT 'Screen 1'," +
            "  theatre_name VARCHAR(100)," +
            "  total_seats  INT DEFAULT 60," +
            "  price        DECIMAL(8,2) DEFAULT 200.00," +
            "  FOREIGN KEY (movie_id) REFERENCES movies(movie_id) ON DELETE CASCADE" +
            ")"
        );

        // Seats
        stmt.execute(
            "CREATE TABLE seats (" +
            "  seat_id     BIGINT PRIMARY KEY AUTO_INCREMENT," +
            "  show_id     BIGINT," +
            "  seat_number VARCHAR(10) NOT NULL," +
            "  is_booked   BOOLEAN DEFAULT false," +
            "  locked_user_id BIGINT," +
            "  lock_time      TIMESTAMP," +
            "  FOREIGN KEY (show_id) REFERENCES shows(show_id) ON DELETE CASCADE" +
            ")"
        );

        // Bookings
        stmt.execute(
            "CREATE TABLE bookings (" +
            "  booking_id   BIGINT PRIMARY KEY AUTO_INCREMENT," +
            "  user_id      BIGINT," +
            "  show_id      BIGINT," +
            "  seat_numbers VARCHAR(300) NOT NULL," +
            "  total_price  DECIMAL(8,2)," +
            "  booked_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
            "  status       VARCHAR(20) DEFAULT 'CONFIRMED'," +
            "  FOREIGN KEY (user_id) REFERENCES users(user_id)," +
            "  FOREIGN KEY (show_id) REFERENCES shows(show_id)" +
            ")"
        );
        stmt.execute("SET FOREIGN_KEY_CHECKS = 1");
        stmt.close();
        System.out.println("[DB] Fresh tables created.");
    }

    private static void seedData(Connection conn) throws SQLException {
        // Default users
        conn.createStatement().execute("INSERT INTO users(username,email,password,role,cyber_credits) VALUES('admin','admin@myticket.in','admin123','admin', 100)");
        conn.createStatement().execute("INSERT INTO users(username,email,password,role,cyber_credits) VALUES('john','john@example.com','john123','user', 100)");
        System.out.println("[DB] Default users inserted.");

        // 2026 Movies with real TMDB poster URLs and YouTube trailer IDs
        String[][] movies = {
            // {title, genre, duration, language, rating, description, poster_url, trailer_id}
            {"Captain America: Brave New World",  "Action/Sci-Fi",     "118", "English", "PG-13",
             "After meeting newly elected U.S. President Thaddeus Ross, Sam finds himself in the middle of an international incident involving a nefarious global plot.",
             "https://image.tmdb.org/t/p/w500/pzIddUEMWhWzfvLI3TwxUG2wGoi.jpg", "73_1biugdKI"},

            {"Thunderbolts*",                     "Action/Superhero",  "127", "English", "PG-13",
             "Seven disillusioned misfits ensnared in a death trap must embark on a dangerous mission, confronting the darkest corners of their pasts.",
             "https://image.tmdb.org/t/p/w500/hqcexYHbiTBfDIdDWxrxPtVndBX.jpg", "X3Xk79M3f_8"},

            {"Mission: Impossible - The Final Reckoning", "Action/Thriller", "169", "English", "PG-13",
             "Ethan Hunt races to stop a terrifying AI known as the Entity that has infiltrated intelligence networks all over the globe.",
             "https://image.tmdb.org/t/p/w500/z53D72EAOxGRqdr7KXXWp9dJiDe.jpg", "JmIep1B64yU"},

            {"A Minecraft Movie",                 "Animation/Adventure","101","English", "PG",
             "Four misfits are pulled through a mysterious portal into the Overworld and must master this cubic wonderland to get back home.",
             "https://image.tmdb.org/t/p/w500/yFHHfHcUgGAxziP1C3lLt0q2T4s.jpg", "7ZfQo-u4vYQ"},

            {"Mickey 17",                         "Sci-Fi/Dark Comedy", "137", "English", "R",
             "Mickey Barnes works for an employer who demands the ultimate commitment — to die, for a living. An unlikely hero in the most extraordinary circumstance.",
             "https://image.tmdb.org/t/p/w500/edKpE9B5qN3e559OuMCLZdW1iBZ.jpg", "wA-IeH4hI6A"},

            {"Karate Kid: Legends",               "Action/Drama",      "110", "English", "PG",
             "Kung fu prodigy Li Fong moves to New York and enters a karate competition, merging two martial arts styles for the ultimate showdown.",
             "https://image.tmdb.org/t/p/w500/c90Lt7OQGsOmhv6x4JoFdoHzw5l.jpg", "uCjD1B0W3g0"},

            {"Jurassic World Rebirth",            "Action/Adventure",  "118", "English", "PG-13",
             "A covert ops expert leads a mission to secure dinosaur genetic material on a mysterious island, uncovering a sinister secret hidden for decades.",
             "https://image.tmdb.org/t/p/w500/1RICxzeoNCAO5NpcRMIgg1XT6fm.jpg", "GIf-0o1JqXg"},

            {"Avengers: Endgame",               "Action/Sci-Fi",     "181", "English", "PG-13",
             "The Avengers assemble once more in the epic conclusion to defeat Thanos and restore the universe.",
             "https://image.tmdb.org/t/p/w500/ulzhLuWrPK07P1YkdWQLZnQh1JL.jpg", "TcMBFSGVi1c"},

            {"Interstellar",                    "Sci-Fi/Adventure",   "169", "English", "PG-13",
             "A team of astronauts travel through a wormhole near Saturn in search of a new home for humanity.",
             "https://image.tmdb.org/t/p/w500/gEU2QniE6E77NI6lCU6MxlNBvIx.jpg", "zSWdZVtXT7E"},

            {"Inception",                       "Sci-Fi/Thriller",     "148", "English", "PG-13",
             "A thief who steals corporate secrets through dream-sharing technology is tasked with planting an idea.",
             "https://image.tmdb.org/t/p/w500/oYuLEt3zVCKq57qu2F8dT7NIa6f.jpg", "YoHD9XEInc0"}
        };

        PreparedStatement ps = conn.prepareStatement(
            "INSERT INTO movies(title,genre,duration,language,rating,description,poster_url,trailer_id) VALUES(?,?,?,?,?,?,?,?)"
        );
        for (String[] m : movies) {
            ps.setString(1, m[0]);
            ps.setString(2, m[1]);
            ps.setInt(3, Integer.parseInt(m[2]));
            ps.setString(4, m[3]);
            ps.setString(5, m[4]);
            ps.setString(6, m[5]);
            ps.setString(7, m[6]);
            ps.setString(8, m[7]);
            ps.addBatch();
        }
        ps.executeBatch();
        ps.close();
        System.out.println("[DB] 10 movies inserted.");

        // Seed shows and seats
        seedShowsAndSeats(conn);
    }

    private static void seedShowsAndSeats(Connection conn) throws SQLException {
        ResultSet mrs = conn.createStatement().executeQuery("SELECT movie_id FROM movies ORDER BY movie_id");
        java.util.List<Integer> ids = new java.util.ArrayList<>();
        while (mrs.next()) ids.add(mrs.getInt(1));
        mrs.close();

        LocalDate base = LocalDate.now();
        String[] dates = {
            base.plusDays(1).toString(), base.plusDays(2).toString(),
            base.plusDays(3).toString(), base.plusDays(4).toString(),
            base.plusDays(5).toString()
        };
        String[] times   = {"10:00 AM", "01:30 PM", "05:00 PM", "09:00 PM"};
        String[] screens = {"Screen 1", "Screen 2", "Screen 3", "IMAX Screen"};
        double[] prices  = {250.00, 300.00, 280.00, 450.00};

        PreparedStatement ps = conn.prepareStatement(
            "INSERT INTO shows(movie_id,show_date,show_time,screen,theatre_name,total_seats,price) VALUES(?,?,?,?,?,?,?)",
            Statement.RETURN_GENERATED_KEYS
        );

        int idx = 0;
        for (int movieId : ids) {
            String theatre = THEATRES[idx % THEATRES.length];
            // 2 dates × 2 times per movie
            for (int d = 0; d < 2; d++) {
                for (int t = 0; t < 2; t++) {
                    ps.setInt(1, movieId);
                    ps.setDate(2, java.sql.Date.valueOf(dates[d]));
                    ps.setString(3, times[t]);
                    ps.setString(4, screens[t % screens.length]);
                    ps.setString(5, theatre);
                    ps.setInt(6, 60);
                    ps.setDouble(7, prices[t % prices.length]);
                    ps.executeUpdate();

                    ResultSet keys = ps.getGeneratedKeys();
                    if (keys.next()) createSeatsForShow(conn, keys.getInt(1));
                    keys.close();
                }
            }
            idx++;
        }
        ps.close();
        System.out.println("[DB] Shows and seats seeded for all 20 movies.");
    }

    public static void createSeatsForShow(Connection conn, int showId) throws SQLException {
        String[] rows = {"A","B","C","D","E","F"};
        PreparedStatement ps = conn.prepareStatement(
            "INSERT INTO seats(show_id,seat_number,is_booked) VALUES(?,?,false)"
        );
        for (String row : rows) {
            for (int num = 1; num <= 10; num++) {
                ps.setInt(1, showId);
                ps.setString(2, row + num);
                ps.addBatch();
            }
        }
        ps.executeBatch();
        ps.close();
    }
}
