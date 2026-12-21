package tutorapplication.others;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Connect {
    private static final Logger logger = Logger.getLogger(Connect.class.getName());
    private static final String PATH = "src/main/resources/resources/connection.properties";

    private String jdbc;
    private String user;
    private String password;

    private Connect() {
        getInfo();
        loadDriver();
    }

    private static class LazyContainer {
        private static final Connect INSTANCE = new Connect();
    }

    public static Connect getInstance() {
        return LazyContainer.INSTANCE;
    }

    public Connection getDBConnection() {
        try {
            return DriverManager.getConnection(jdbc, user, password);
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error in Connect.java retrieving connection", e);
            return null;
        }
    }

    private void loadDriver() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            logger.log(Level.SEVERE, "MySQL JDBC Driver not found in classpath", e);
        }
    }

    private void getInfo() {
        try (FileInputStream fileInputStream = new FileInputStream(PATH)) {
            Properties prop = new Properties();
            prop.load(fileInputStream);

            this.jdbc = prop.getProperty("JDBC_URL");
            this.user = prop.getProperty("USER");
            this.password = prop.getProperty("db.pkn_val");
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to load connection configuration file", e);
        }
    }
}