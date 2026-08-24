package com.example.coursemanagement.http;

import com.example.coursemanagement.model.Course;
import com.example.coursemanagement.service.CourseService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.fasterxml.jackson.databind.ObjectMapper;


import java.io.IOException;
import java.io.OutputStream;
import java.sql.SQLException;

public class CourseHttpHandler implements HttpHandler {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private  final CourseService courseService;

    public CourseHttpHandler(CourseService courseService){
        this.courseService= courseService;
    }

    private void sendJson(HttpExchange exchange, int statusCode,Object obj) throws IOException {

        exchange.getResponseHeaders().set("Content-Type", "application/json");

        byte[] bytes = objectMapper.writeValueAsBytes(obj);
        exchange.sendResponseHeaders(statusCode,bytes.length);

        OutputStream output = exchange.getResponseBody();
        output.write(bytes);
    }

// throws IOException, SQLException
    private void createCourse(HttpExchange exchange) {

        Course course = null;
        try {
            course = objectMapper.readValue(exchange.getRequestBody(), Course.class);
        } catch (IOException e) {
            System.out.println(e.getMessage());
            throw new RuntimeException(e);
        }

        Course createdCourse = null;
        try {
            createdCourse = courseService.createCourse(course);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            sendJson(exchange,201, createdCourse);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    private void getCourseById(HttpExchange exchange, int id) throws IOException {

        Course course = courseService.getCourseById(id);
        sendJson(exchange, 200, course);
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = String.valueOf(exchange.getRequestURI());

        if(method.equals("POST") && path.equals("/api/v1/courses") ){
            createCourse(exchange);
        }
        if(method.equals("GET") && path.startsWith("/api/v1/courses/")){
            String idText = path.substring("/api/v1/courses/".length());
            int id = Integer.parseInt(idText);
            getCourseById(exchange, id);
        }
    }
}
