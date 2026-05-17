package chatclientfx;



import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/ChatDatabase?useSSL=false&serverTimezone=UTC";

    private static final String USER = "root";
    private static final String PASSWORD = "";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("MySQL Driver Loaded");
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL Driver NOT FOUND");
            e.printStackTrace();
        }
    }

    public static Connection connect() {

        try {
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);

            System.out.println("Database Connected Successfully");

            return conn;

        } catch (SQLException e) {
            System.out.println("Database connection FAILED");
            e.printStackTrace();
            return null;
        }
    }
}