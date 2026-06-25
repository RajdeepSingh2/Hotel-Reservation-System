import java.sql.*;

public class DBTest {

    static final String DB_URL = "jdbc:mysql://localhost:3306/hotel_db";
    static final String USER = "YOUR_DB_USERNAME";
    static final String PASS = "YOUR_DB_PASSWORD";

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
            Statement stmt = conn.createStatement();

            ResultSet rs = stmt.executeQuery("SELECT * FROM rooms");

            System.out.println("ROOM LIST FROM DATABASE:");
            while (rs.next()) {
                System.out.println(
                        rs.getString("room_number") + " | " +
                                rs.getString("room_type") + " | " +
                                rs.getDouble("price") + " | " +
                                rs.getBoolean("availability"));
            }

            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
