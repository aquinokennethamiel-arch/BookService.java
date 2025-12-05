package com.library.services;

import com.library.models.Book;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class BookService {

    private static final Path FILE = Paths.get("books.csv");

    public static List<Book> loadAll() {
        List<Book> out = new ArrayList<>();
        try {
            if (Files.notExists(FILE)) {
                out.add(new Book("1", "Sample Book", "Unknown", ""));
                saveAll(out);
                return out;
            }

            for (String l : Files.readAllLines(FILE)) {
                if (l.trim().isEmpty()) continue;
                String[] p = l.split("\\|", -1);
                out.add(new Book(p[0], p[1], p[2], p[3]));
            }
        } catch (Exception ignored) {}
        return out;
    }

    public static void saveAll(List<Book> list) {
        try (BufferedWriter bw = Files.newBufferedWriter(FILE)) {
            for (Book b : list)
                bw.write(b.getId() + "|" + b.getTitle() + "|" + b.getAuthor() + "|" + b.getCoverPath() + "\n");
        } catch (Exception ignored) {}
    }

    public static void addBook(String title, String author, String cover) {
        List<Book> list = loadAll();
        int max = list.stream().mapToInt(b -> Integer.parseInt(b.getId())).max().orElse(0);
        list.add(new Book(String.valueOf(max + 1), title, author, cover));
        saveAll(list);
    }

    public static void deleteBook(String id) {
        List<Book> list = loadAll();
        list.removeIf(b -> b.getId().equals(id));
        saveAll(list);
    }

    public static void editBook(String id, String title, String author, String cover) {
        List<Book> list = loadAll();
        for (Book b : list) {
            if (b.getId().equals(id)) {
                b.setTitle(title);
                b.setAuthor(author);
                b.setCoverPath(cover);
            }
        }
        saveAll(list);
    }

    public static long countBooks() {
        return loadAll().size();
    }

    public static long countBorrowed() {
        return loadAll().stream().filter(b -> BorrowService.isBorrowed(b.getId())).count();
    }
}
