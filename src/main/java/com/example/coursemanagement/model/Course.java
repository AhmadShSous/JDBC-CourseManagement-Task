package com.example.coursemanagement.model;

import java.math.BigInteger;

public class Course {
    private int capacity;
    private String description;
    private String title;
    private BigInteger id;
    public Course(int id, String title, String description, int capacity) {
    }
    public Course(){

    }
    public Course (BigInteger id, String title, String description, int capacity){
        this.id =id;
        this.capacity = capacity;
        this.description = description;
        this.title = title;
    }

    public BigInteger getId() {
        return id;
    }

    public void setId(BigInteger id) {
        this.id = id;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
