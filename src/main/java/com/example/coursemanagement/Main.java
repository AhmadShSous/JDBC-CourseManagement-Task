package com.example.coursemanagement;

import com.example.coursemanagement.http.CourseHttpHandler;
import com.example.coursemanagement.repository.CourseRepository;
import com.example.coursemanagement.service.CourseService;
import com.sun.net.httpserver.HttpServer;

import java.net.InetSocketAddress;

public class Main {

    public static void main(String[] args) throws Exception {
        CourseRepository repository = new CourseRepository();
        CourseService service = new CourseService(repository);
        CourseHttpHandler handler = new CourseHttpHandler(service);
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/api/v1/courses", handler);
        server.start();

        System.out.println("Server running on port 8080");
    }
}