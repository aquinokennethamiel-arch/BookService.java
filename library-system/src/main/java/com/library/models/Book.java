package com.library.models;

public class Book {

    private String id;
    private String title;
    private String author;
    private String coverPath;

    public Book(String id, String title, String author, String coverPath) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.coverPath = (coverPath == null) ? "" : coverPath;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getCoverPath() {
        return coverPath;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setCoverPath(String coverPath) {
        this.coverPath = coverPath;
    }
}
