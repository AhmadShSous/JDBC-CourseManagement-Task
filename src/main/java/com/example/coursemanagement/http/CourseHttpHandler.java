package com.example.coursemanagement.http;

import com.example.coursemanagement.model.Course;
import com.example.coursemanagement.service.CourseService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.fasterxml.jackson.databind.ObjectMapper;


import java.io.IOException;
import java.io.OutputStream;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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


    private void getAllUsers(HttpExchange exchange, int page, int limit) throws IOException {
        List<Course> courses = courseService.getAllUsers(page, limit);
        sendJson(exchange, 200, courses);
    }

    private void updateCourse(HttpExchange exchange,int id){

        Course course = null;
        try {
            course = objectMapper.readValue(exchange.getRequestBody(), Course.class);
        } catch (IOException e) {
            System.out.println(e.getMessage());
            throw new RuntimeException(e);
        }

        Course updatedCourse = null;
        updatedCourse = courseService.updatingCourse(course,id);
        try {
            if(updatedCourse == null){
                try {
                    sendJson(exchange, 404, "Course not found");
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }

            }
            else {
                sendJson(exchange, 200, updatedCourse);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    private void deleteCourse(HttpExchange exchange, int id) {
        boolean deleted = courseService.deleteCourse(id);
        if (!deleted) {
            try {
                sendJson(exchange, 404, "Course not found");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            return;
        }
        try {
            exchange.sendResponseHeaders(204, -1);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = String.valueOf(exchange.getRequestURI());

        if(method.equals("POST") && path.equals("/api/v1/courses") ){
            if (!authorize(exchange, new String[]{"ADMIN"})) {
                return;
            }
            createCourse(exchange);
        }
        if(method.equals("GET") && path.startsWith("/api/v1/courses/")){
            if (!authorize(exchange, new String[]{"USER"})) {
                return;
            }
            String idText = path.substring("/api/v1/courses/".length());
            int id = Integer.parseInt(idText);
            getCourseById(exchange, id);
        }
        if(method.equals("GET") && path.startsWith("/api/v1/courses?")){
            int queryStart = path.indexOf('?');
            String query = path.substring(queryStart + 1);
            String[] params = query.split("&&");
            String pageValue = null;
            String limitValue = null;

            for (String param : params) {
                if (param.startsWith("page=")) {
                    pageValue = param.substring("page=".length());
                }
                if (param.startsWith("size=")) {
                    limitValue = param.substring("size=".length());
                }
            }
            int page = Integer.parseInt(pageValue);
            System.out.println(page);
            int limit = Integer.parseInt(limitValue);
            System.out.println(limit);
            getAllUsers(exchange,page, limit);
            System.out.println(limit);

        }
        if (method.equals("PUT") && path.startsWith("/api/v1/courses/")){
            if (!authorize(exchange, new String[]{"TEACHER", "ADMIN"})) {
                return;
            }

            String idText = path.substring("/api/v1/courses/".length());
            int id = Integer.parseInt(idText);
            updateCourse(exchange,id);

        }
        if (method.equals("DELETE") && path.startsWith("/api/v1/courses/")){
            if (!authorize(exchange, new String[]{"ADMIN"})) {
                return;
            }
            String idText = path.substring("/api/v1/courses/".length());
            int id = Integer.parseInt(idText);
            deleteCourse(exchange, id);
        }
    }

    private boolean authorize(HttpExchange exchange, String[] allowedRoles) {
        String role = exchange.getRequestHeaders().getFirst("ROLE");
        if (role == null || role.isBlank()) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", 401);
            response.put("error", "UNAUTHORIZED");
            try {
                sendJson(exchange, 401, response);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            return false;
        }

        if (!role.equals("USER") && !role.equals("ADMIN") && !role.equals("TEACHER")) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", 403);
            response.put("error", "FORBIDDEN");
            try {
                sendJson(exchange, 403, response);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            return false;
        }

        for (String allowedRole : allowedRoles) {
            if (role.equals(allowedRole)) {
                return true;
            }
        }

        Map<String, Object> response = new HashMap<>();
        response.put("status", 403);
        response.put("error", "FORBIDDEN");
        try {
            sendJson(exchange, 403, response);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return false;
    }

}
