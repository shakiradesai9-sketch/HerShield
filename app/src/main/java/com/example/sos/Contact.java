package com.example.sos;

public class Contact {
    private String name;
    private String number;

    // Required empty constructor for Firestore
    public Contact() {}

    public Contact(String name, String number) {
        this.name = name;
        this.number = number;
    }

    public String getName() {
        return name;
    }

    public String getNumber() {
        return number;
    }
}
