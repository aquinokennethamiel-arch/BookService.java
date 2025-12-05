package com.library.models;

public class Reservation {

    private String username;
    private String bookTitle;
    private String date;
    private String status;

    public Reservation(String username, String bookTitle, String date, String status) {
        this.username = username;
        this.bookTitle = bookTitle;
        this.date = date;
        this.status = status;
    }

    public String getUsername() { return username; }
    public String getBookTitle() { return bookTitle; }
    public String getDate() { return date; }
    public String getStatus() { return status; }

    public void setStatus(String status) {
        this.status = status;
    }
}
