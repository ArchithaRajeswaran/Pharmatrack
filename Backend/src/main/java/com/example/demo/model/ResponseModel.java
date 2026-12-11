package com.example.demo.model;

public class ResponseModel {

    private String status;
    private String message;
    private Object user;

    public ResponseModel() {}

    public ResponseModel(String status, String message, Object user) {
        this.status = status;
        this.message = message;
        this.user = user;
    }

    public String getStatus() { return status; }
    public String getMessage() { return message; }
    public Object getUser() { return user; }

    public void setStatus(String status) { this.status = status; }
    public void setMessage(String message) { this.message = message; }
    public void setUser(Object user) { this.user = user; }
}
