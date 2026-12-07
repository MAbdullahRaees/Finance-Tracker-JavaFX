package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    
	private static final String URL ="jdbc:mysql://localhost:3306/finance_tracker_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER     = "root";          // change as needed
    private static final String PASSWORD = "";              // change as needed
    private static final String DRIVER   = "com.mysql.cj.jdbc.Driver";

        private static DBConnection instance;
    private Connection connection;

    private DBConnection() throws SQLException {
        try {
            Class.forName(DRIVER);
            this.connection = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found. Add mysql-connector-java to classpath.", e);
        }
    }

   
    public static DBConnection getInstance() throws SQLException {
        if (instance == null || instance.connection.isClosed()) {
            instance = new DBConnection();
        }
        return instance;
    }

    
    public Connection getConnection() {
        return connection;
    }

   
    public static void closeConnection() {
        if (instance != null) {
            try {
                if (instance.connection != null && !instance.connection.isClosed()) {
                    instance.connection.close();
                }
            } catch (SQLException e) {
                System.err.println("Error closing DB connection: " + e.getMessage());
            } finally {
                instance = null;
            }
        }
    }
}
