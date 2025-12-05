package com.library.services;

import com.library.models.Reservation;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class ReservationService {

    private static final Path FILE = Paths.get("reservations.csv");

    public static List<Reservation> loadAll() {
        List<Reservation> out = new ArrayList<>();

        try {
            if (Files.notExists(FILE)) return out;

            for (String l : Files.readAllLines(FILE)) {
                if (l.isBlank()) continue;

                String[] p = l.split(",", -1);

                out.add(new Reservation(
                        p[0], // username
                        p[1], // book title
                        p[2], // date
                        p[3]  // status
                ));
            }
        } catch (Exception ignored) {}

        return out;
    }

    private static void saveAll(List<Reservation> list) {
        try (BufferedWriter bw = Files.newBufferedWriter(FILE)) {
            for (Reservation r : list) {
                bw.write(r.getUsername() + "," +
                        r.getBookTitle() + "," +
                        r.getDate() + "," +
                        r.getStatus());
                bw.newLine();
            }
        } catch (Exception ignored) {}
    }

    public static void add(String user, String title, String date) {
        try {
            Files.write(FILE,
                    (user + "," + title + "," + date + ",Pending\n").getBytes(),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND);
        } catch (Exception ignored) {}
    }

    public static void updateStatus(Reservation r, String newStatus) {
        List<Reservation> list = loadAll();

        for (Reservation x : list) {
            if (x.getUsername().equals(r.getUsername()) &&
                    x.getBookTitle().equals(r.getBookTitle()) &&
                    x.getDate().equals(r.getDate())) {

                x.setStatus(newStatus);
            }
        }

        saveAll(list);
    }

    public static void delete(Reservation target) {
        List<Reservation> list = new ArrayList<>();

        for (Reservation r : loadAll()) {
            boolean same =
                    r.getUsername().equals(target.getUsername()) &&
                            r.getBookTitle().equals(target.getBookTitle()) &&
                            r.getDate().equals(target.getDate());

            if (!same) list.add(r);
        }

        saveAll(list);
    }

    // ✅ REQUIRED BY DashboardController
    public static int countByStatus(String status) {
        return (int) loadAll().stream()
                .filter(r -> r.getStatus().equalsIgnoreCase(status))
                .count();
    }
}
