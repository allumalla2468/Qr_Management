package com.example.qr_management.model;


public class LoginResponse {

    public String message;
    public User user;

    public static class User {

        public String id;
        public String name;
        public String role;
        public String password;

    }

}