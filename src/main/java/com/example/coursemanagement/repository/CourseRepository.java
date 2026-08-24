package com.example.coursemanagement.repository;

import com.example.coursemanagement.config.DatabaseConnection;
import com.example.coursemanagement.model.Course;

import java.math.BigInteger;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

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

    public List<Course> findAllByPagingation(int page, int limit) {
        List<Course> courses = new ArrayList<>();
        int offset = (page - 1) * limit;
        String sql = "SELECT * from courses order by id LIMIT ? OFFSET ? ";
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
            statement.setInt(1, limit);
            statement.setInt(2, offset);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            ResultSet resultSet= statement.executeQuery();
            while (resultSet.next()) {

                courses.add(new Course(
                        resultSet.getBigDecimal("id").toBigInteger(),
                        resultSet.getString("title"),
                        resultSet.getString("description"),
                        resultSet.getInt("capacity")));
            }
            return courses;

        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }

    }

    public Course update(Course course, int id) {
        String sql = "UPDATE courses SET title = ?, description = ?, capacity = ? WHERE id = ?";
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

            statement.setString(1, course.getTitle());
            statement.setString(2, course.getDescription());
            statement.setInt(3, course.getCapacity());
            statement.setInt(4,id);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            int rows = statement.executeUpdate();
            if (rows == 0) {
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }


        course.setId(BigInteger.valueOf(id));

        return course;
    }

    public boolean deleteById(int id) {
        String sql = "DELETE FROM courses WHERE id = ?";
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

        int rows = 0;
        try {
            rows = statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return rows > 0;

    }
}
