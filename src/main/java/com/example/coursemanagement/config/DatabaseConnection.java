package com.example.coursemanagement.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {

    private static DatabaseConnection instance;
    private static String url;
    private static String username;
    private static String password;

    private DatabaseConnection() {
        loadProperties();
    }

    public static synchronized void setInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
    }

    private void loadProperties() {
        try (FileInputStream input = new FileInputStream("src/main/java/com/example/coursemanagement/config/db.properties")) {
            Properties props = new Properties();
            props.load(input);
            url = props.getProperty("db.url");
            username = props.getProperty("db.username");
            password = props.getProperty("db.password");

        } catch (IOException e) {
            throw new RuntimeException("Error loading database properties", e);
        }
    }

    public static Connection getConnection()throws SQLException {
        DatabaseConnection.setInstance();
        return DriverManager.getConnection(DatabaseConnection.url, DatabaseConnection.username, DatabaseConnection.password);

    }
}
