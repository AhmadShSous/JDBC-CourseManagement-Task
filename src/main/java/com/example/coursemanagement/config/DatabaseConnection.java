package com.example.coursemanagement.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static  String url = "jdbc:mysql://localhost:3306/mydb";
    private static String userName = "root";
    private static String password = "abc.1234";
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url,userName,password);
    }
}
