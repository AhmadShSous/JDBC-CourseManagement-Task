package com.example.coursemanagement.service;

import com.example.coursemanagement.model.Course;
import com.example.coursemanagement.repository.CourseRepository;

import java.sql.SQLException;
import java.util.List;

public class CourseService {
    private final CourseRepository courseRepository ;
    public  CourseService(CourseRepository courseRepository){
        this.courseRepository = courseRepository;
    }

    public Course getCourseById(int id) {
        return courseRepository.findById(id);
    }

    public Course createCourse(Course course) throws SQLException {
            if(course.getCapacity() == 0 || course.getCapacity() < 0){
                throw new IllegalArgumentException("Capcity can not be zero or negative valaue");
            }
            if(course.getTitle() ==  null || course.getTitle().isBlank()){
                throw new IllegalArgumentException("required title");
            }
        return courseRepository.save(course);
    }

    public List<Course> getAllUsers(int page, int limit) {
        if (page < 0 || limit <= 0) {
            throw new IllegalArgumentException("paging and limit not can be negative");
        }
        return courseRepository.findAllByPagingation(page,limit);
    }

    public Course updatingCourse(Course course, int id) {
        return courseRepository.update(course,id);
    }

    public boolean deleteCourse(int id) {
        return courseRepository.deleteById(id);
    }
}
