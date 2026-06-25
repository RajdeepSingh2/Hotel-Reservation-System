import com.sun.net.httpserver.*;

import java.io.FileInputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class HotelServer {

    // ===================== MAIN =====================
    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/rooms", new RoomsHandler());
        server.createContext("/book", new BookHandler());
        server.createContext("/cancel", new CancelHandler());

        server.createContext("/signup", new SignupHandler());
        server.createContext("/login", new LoginHandler());

        server.createContext("/admin/addRoom", new AddRoomHandler());
        server.createContext("/admin/deleteRoom", new DeleteRoomHandler()); // ✅ NEW

        server.setExecutor(null);
        server.start();
        System.out.println("Server running on http://localhost:8080");
    }

    // ===================== DB =====================
    private static Connection getConnection() throws Exception {
        Properties p = new Properties();
        p.load(new FileInputStream("config.properties"));
        return DriverManager.getConnection(
                p.getProperty("db.url"),
                p.getProperty("db.username"),
                p.getProperty("db.password"));
    }

    // ===================== ROOMS =====================
    static class RoomsHandler implements HttpHandler {
        public void handle(HttpExchange ex) {
            try (Connection c = getConnection()) {
                ResultSet rs = c.createStatement()
                        .executeQuery("SELECT room_number, room_type, price, booked FROM rooms");

                StringBuilder json = new StringBuilder("[");

                while (rs.next()) {
                    json.append("{")
                            .append("\"room_number\":\"").append(rs.getString("room_number")).append("\",")
                            .append("\"room_type\":\"").append(rs.getString("room_type")).append("\",")
                            .append("\"price\":").append(rs.getDouble("price")).append(",")
                            .append("\"booked\":").append(rs.getBoolean("booked"))
                            .append("},");
                }

                if (json.charAt(json.length() - 1) == ',')
                    json.deleteCharAt(json.length() - 1);

                json.append("]");
                send(ex, json.toString());

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // ===================== BOOK =====================
    static class BookHandler implements HttpHandler {
        public void handle(HttpExchange ex) {
            try {
                String body = new String(ex.getRequestBody().readAllBytes());
                Map<String, String> m = parse(body);

                String room = m.get("room_number");
                String guest = m.get("guest_name");
                String in = m.get("check_in");
                String out = m.get("check_out");

                if (room == null || guest == null || in == null || out == null || guest.isEmpty()) {
                    send(ex, "INVALID_INPUT");
                    return;
                }

                Date checkIn = Date.valueOf(in);
                Date checkOut = Date.valueOf(out);
                Date today = new Date(System.currentTimeMillis());

                if (checkIn.before(today)) {
                    send(ex, "CHECKIN_IN_PAST");
                    return;
                }
                if (!checkOut.after(checkIn)) {
                    send(ex, "INVALID_DATE_RANGE");
                    return;
                }

                Connection c = getConnection();
                c.setAutoCommit(false);

                PreparedStatement lock = c.prepareStatement(
                        "UPDATE rooms SET booked=1 WHERE room_number=? AND booked=0");
                lock.setString(1, room);

                if (lock.executeUpdate() == 0) {
                    c.rollback();
                    send(ex, "ALREADY_BOOKED");
                    return;
                }

                PreparedStatement ins = c.prepareStatement(
                        "INSERT INTO reservations (room_number, guest_name, check_in, check_out) VALUES (?,?,?,?)");

                ins.setString(1, room);
                ins.setString(2, guest);
                ins.setDate(3, checkIn);
                ins.setDate(4, checkOut);
                ins.executeUpdate();

                c.commit();
                c.close();
                send(ex, "BOOKED");

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // ===================== CANCEL =====================
    static class CancelHandler implements HttpHandler {
        public void handle(HttpExchange ex) {
            try (Connection c = getConnection()) {
                String room = new String(ex.getRequestBody().readAllBytes()).split("=")[1];
                PreparedStatement ps = c.prepareStatement(
                        "UPDATE rooms SET booked=0 WHERE room_number=?");
                ps.setString(1, room);
                ps.executeUpdate();
                send(ex, "CANCELLED");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // ===================== AUTH =====================
    static class SignupHandler implements HttpHandler {
        public void handle(HttpExchange ex) {
            try (Connection c = getConnection()) {
                Map<String, String> m = parse(new String(ex.getRequestBody().readAllBytes()));
                PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO users(username,password,role) VALUES (?,?,?)");
                ps.setString(1, m.get("username"));
                ps.setString(2, m.get("password"));
                ps.setString(3, "user");
                ps.executeUpdate();
                send(ex, "SIGNED_UP");
            } catch (Exception e) {
                sendQuiet(ex, "USER_EXISTS");
            }
        }
    }

    static class LoginHandler implements HttpHandler {
        public void handle(HttpExchange ex) {
            try (Connection c = getConnection()) {
                Map<String, String> m = parse(new String(ex.getRequestBody().readAllBytes()));
                PreparedStatement ps = c.prepareStatement(
                        "SELECT role FROM users WHERE username=? AND password=?");
                ps.setString(1, m.get("username"));
                ps.setString(2, m.get("password"));
                ResultSet rs = ps.executeQuery();

                if (rs.next())
                    send(ex, "LOGIN_" + rs.getString(1).toUpperCase());
                else
                    send(ex, "INVALID_LOGIN");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // ===================== ADMIN ADD =====================
    static class AddRoomHandler implements HttpHandler {
        public void handle(HttpExchange ex) {
            try (Connection c = getConnection()) {
                Map<String, String> m = parse(new String(ex.getRequestBody().readAllBytes()));

                PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO rooms (room_number, room_type, price, booked) VALUES (?,?,?,0)");

                ps.setString(1, m.get("room_number"));
                ps.setString(2, m.get("room_type"));
                ps.setDouble(3, Double.parseDouble(m.get("price")));

                ps.executeUpdate();
                send(ex, "ROOM_ADDED");

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // ===================== ADMIN DELETE =====================
    static class DeleteRoomHandler implements HttpHandler {
        public void handle(HttpExchange ex) {
            try (Connection c = getConnection()) {
                Map<String, String> m = parse(new String(ex.getRequestBody().readAllBytes()));
                String room = m.get("room_number");

                PreparedStatement ps = c.prepareStatement(
                        "DELETE FROM rooms WHERE room_number=?");
                ps.setString(1, room);

                int rows = ps.executeUpdate();
                if (rows > 0)
                    send(ex, "ROOM_DELETED");
                else
                    send(ex, "ROOM_NOT_FOUND");

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // ===================== UTILS =====================
    static Map<String, String> parse(String body) {
        Map<String, String> m = new HashMap<>();
        for (String p : body.split("&")) {
            String[] kv = p.split("=");
            if (kv.length == 2)
                m.put(kv[0], kv[1]);
        }
        return m;
    }

    static void send(HttpExchange ex, String msg) throws Exception {
        ex.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        ex.sendResponseHeaders(200, msg.length());
        OutputStream os = ex.getResponseBody();
        os.write(msg.getBytes());
        os.close();
    }

    static void sendQuiet(HttpExchange ex, String msg) {
        try {
            send(ex, msg);
        } catch (Exception ignored) {
        }
    }
}
