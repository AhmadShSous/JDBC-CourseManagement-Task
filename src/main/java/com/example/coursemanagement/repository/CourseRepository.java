package com.example.coursemanagement.repository;

import com.example.coursemanagement.config.DatabaseConnection;
import com.example.coursemanagement.model.Course;

import java.math.BigInteger;
import java.sql.*;

public class CourseRepository {

    public Course save(Course course) throws SQLException {
        String sql = "INSERT INTO courses (title, description, capacity) VALUES (?, ?, ?)";
        Connection connection = null;
        try {
            connection = DatabaseConnection.getConnection();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        PreparedStatement statement = null;
        try {
            statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        statement.setString(1, course.getTitle());
        statement.setString(2, course.getDescription());
        statement.setInt(3, course.getCapacity());

        statement.executeUpdate();

        ResultSet keys = statement.getGeneratedKeys();
        if (keys.next()) {
                course.setId(BigInteger.valueOf(keys.getInt(1)));
        }

            return course;
    }


    public Course findById(int id) {
        String sql = "SELECT * from courses where id = ?";
        Connection connection = null;
        try {
            connection = DatabaseConnection.getConnection();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        PreparedStatement statement = null;
        try {
            statement = connection.prepareStatement(sql);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            statement.setInt(1, id);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            ResultSet resultSet= statement.executeQuery();
            if (resultSet.next()) {

                return new Course(
                        resultSet.getBigDecimal("id").toBigInteger(),
                        resultSet.getString("title"),
                        resultSet.getString("description"),
                        resultSet.getInt("capacity")
                );
            }



            return null;
            } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }

    }
}
