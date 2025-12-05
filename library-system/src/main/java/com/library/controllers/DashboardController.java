package com.library.controllers;

import com.library.models.Reservation;
import com.library.services.BookService;
import com.library.services.BorrowService;
import com.library.services.ReservationService;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;

public class DashboardController {

    @FXML private Label lblTotalBooks;
    @FXML private Label lblBorrowedBooks;
    @FXML private Label lblPendingReservations;

    @FXML private TableView<Reservation> tableReservations;
    @FXML private TableColumn<Reservation, String> colUser;
    @FXML private TableColumn<Reservation, String> colBook;
    @FXML private TableColumn<Reservation, String> colDate;
    @FXML private TableColumn<Reservation, String> colStatus;

    private ObservableList<Reservation> reservationList;

    @FXML
    public void initialize() {
        loadStats();
        setupTable();
        loadRecentReservations();
    }

    private void loadStats() {
        int totalBooks = BookService.loadAll().size();
        int borrowedCount = BorrowService.listAll().size();
        int pendingCount = ReservationService.countByStatus("Pending");

        lblTotalBooks.setText(String.valueOf(totalBooks));
        lblBorrowedBooks.setText(String.valueOf(borrowedCount));
        lblPendingReservations.setText(String.valueOf(pendingCount));
    }

    private void setupTable() {
        colUser.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUsername()));
        colBook.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getBookTitle()));
        colDate.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDate()));
        colStatus.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));
    }

    private void loadRecentReservations() {
        List<Reservation> list = ReservationService.loadAll();

        reservationList = FXCollections.observableArrayList(list);
        tableReservations.setItems(reservationList);
    }
}
