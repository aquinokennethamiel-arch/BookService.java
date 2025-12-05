package com.library.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.Parent;
import java.io.IOException;

public class MainController {

    @FXML private StackPane contentArea; // <-- FIXED!
    @FXML private Button btnDashboard;
    @FXML private Button btnBooks;
    @FXML private Button btnReservations;
    @FXML private Button btnTransactions;
    @FXML private Button btnAnnouncements;
    @FXML private Button btnReports;
    @FXML private Button btnSettings;

    public void initialize() {
        loadScreen("dashboard.fxml");

        btnDashboard.setOnAction(e -> loadScreen("dashboard.fxml"));
        btnBooks.setOnAction(e -> loadScreen("books.fxml"));
        btnReservations.setOnAction(e -> loadScreen("reservations.fxml"));
        btnTransactions.setOnAction(e -> loadScreen("transactions.fxml"));
        btnAnnouncements.setOnAction(e -> loadScreen("announcements.fxml"));
        btnReports.setOnAction(e -> loadScreen("reports.fxml"));
        btnSettings.setOnAction(e -> loadScreen("settings.fxml"));
    }

    private void loadScreen(String name) {
        try {
            Parent page = FXMLLoader.load(getClass().getResource("/fxml/" + name));
            contentArea.getChildren().setAll(page); // <-- FIXED!
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
