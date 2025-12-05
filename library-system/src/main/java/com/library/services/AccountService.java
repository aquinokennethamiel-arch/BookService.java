package com.library.services;

import com.library.models.Account;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class AccountService {

    private static final Path FILE = Paths.get("accounts.csv");

    public static List<Account> loadAll() {
        List<Account> out = new ArrayList<>();

        try {
            if (Files.notExists(FILE)) {
                out.add(new Account("admin", "admin", "admin123"));
                saveAll(out);
                return out;
            }

            for (String line : Files.readAllLines(FILE)) {
                if (line.isBlank()) continue;

                String[] p = line.split(",", -1);
                out.add(new Account(p[0], p[1], p[2]));
            }

        } catch (Exception ignored) {}

        return out;
    }

    public static void saveAll(List<Account> list) {
        try (BufferedWriter bw = Files.newBufferedWriter(FILE)) {
            for (Account a : list) {
                bw.write(a.getRole() + "," + a.getUsername() + "," + a.getPassword());
                bw.newLine();
            }
        } catch (Exception ignored) {}
    }

    public static Account authenticate(String user, String pass) {
        return loadAll().stream()
                .filter(a -> a.getUsername().equalsIgnoreCase(user))
                .filter(a -> a.getPassword().equals(pass))
                .findFirst()
                .orElse(null);
    }

    public static boolean register(String role, String user, String pass) {

        List<Account> list = loadAll();

        if (list.stream().anyMatch(a ->
                a.getUsername().equalsIgnoreCase(user)))
            return false;

        list.add(new Account(role, user, pass));
        saveAll(list);
        return true;
    }


    public static boolean usernameExists(String username) {
        return loadAll().stream().anyMatch(a -> a.getUsername().equalsIgnoreCase(username));
    }

}
