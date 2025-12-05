package com.library.services;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class BorrowService {

    private static final Path FILE = Paths.get("borrowed.csv");

    public static boolean isBorrowed(String bookId) {
        try {
            if (Files.notExists(FILE)) return false;
            List<String> lines = Files.readAllLines(FILE);
            return lines.stream().anyMatch(l -> l.split(",", -1)[0].equals(bookId));
        } catch (Exception e) {
            return false;
        }
    }

    public static String whoBorrowed(String bookId) {
        try {
            if (Files.notExists(FILE)) return null;

            for (String l : Files.readAllLines(FILE)) {
                String[] p = l.split(",", -1);
                if (p[0].equals(bookId)) return p[1];
            }
        } catch (Exception ignored) {}

        return null;
    }

    public static void borrow(String bookId, String user) {
        try {
            Files.write(FILE, (bookId + "," + user + "\n").getBytes(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (Exception ignored) {}
    }

    public static void returns(String bookId) {
        try {
            if (Files.notExists(FILE)) return;

            List<String> out = new ArrayList<>();

            for (String l : Files.readAllLines(FILE)) {
                String[] p = l.split(",", -1);
                if (!p[0].equals(bookId)) out.add(l);
            }

            Files.write(FILE, out);
        } catch (Exception ignored) {}
    }

    public static List<String> listBorrowedBy(String user) {
        List<String> out = new ArrayList<>();

        try {
            if (Files.notExists(FILE)) return out;

            for (String l : Files.readAllLines(FILE)) {
                String[] p = l.split(",", -1);
                if (p[1].equalsIgnoreCase(user)) out.add(p[0]);
            }
        } catch (Exception ignored) {}

        return out;
    }

    // ✅ REQUIRED BY DashboardController
    public static List<String> listAll() {
        List<String> out = new ArrayList<>();
        try {
            if (Files.notExists(FILE)) return out;
            out.addAll(Files.readAllLines(FILE));
        } catch (Exception ignored) {}
        return out;
    }
}
