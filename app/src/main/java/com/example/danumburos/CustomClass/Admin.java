package com.example.danumburos.CustomClass;

public class Admin {
    private String id;
    private String name;
    private boolean isAdmin;

    public Admin() {

    }

    public Admin(String id, String name, boolean isAdmin) {
        this.id = id;
        this.name = name;
        this.isAdmin = isAdmin;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isAdmin() {
        return isAdmin;
    }
}
