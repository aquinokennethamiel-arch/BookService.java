package com.library.controllers;

import com.library.models.Book;
import com.library.models.Reservation;
import com.library.services.BookService;
import com.library.services.ReservationService;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class ReservationsController {

    @FXML private TableView<Reservation> tableReservations;
    @FXML private TableColumn<Reservation, String> colUser;
    @FXML private TableColumn<Reservation, String> colBook;
    @FXML private TableColumn<Reservation, String> colDate;
    @FXML private TableColumn<Reservation, String> colStatus;
    @FXML private TableColumn<Reservation, String> colActions;

    @FXML private TextField searchField;
    @FXML private Button btnNew;
    @FXML private Button btnRefresh;

    private ObservableList<Reservation> masterList;

    @FXML
    public void initialize() {
        colUser.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUsername()));
        colBook.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getBookTitle()));
        colDate.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDate()));
        colStatus.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));

        colActions.setCellFactory(col -> new TableCell<>() {

            private final Button btnApprove = new Button("Approve");
            private final Button btnReject = new Button("Reject");
            private final Button btnReady = new Button("Ready");
            private final Button btnCollected = new Button("Collected");
            private final Button btnDel = new Button("Delete");

            {
                btnApprove.setOnAction(e -> updateStatus("Approved"));
                btnReject.setOnAction(e -> updateStatus("Rejected"));
                btnReady.setOnAction(e -> updateStatus("Ready for Pickup"));
                btnCollected.setOnAction(e -> updateStatus("Collected"));
                btnDel.setOnAction(e -> delete());
            }

            private Reservation getR() {
                return tableReservations.getItems().get(getIndex());
            }

            private void updateStatus(String st) {
                ReservationService.updateStatus(getR(), st);
                loadReservations();
            }

            private void delete() {
                ReservationService.delete(getR());
                loadReservations();
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                    return;
                }

                HBox row = new HBox(5, btnApprove, btnReject, btnReady, btnCollected, btnDel);
                setGraphic(row);
            }
        });

        loadReservations();

        btnNew.setOnAction(e -> addReservation());
        btnRefresh.setOnAction(e -> loadReservations());
        searchField.textProperty().addListener((o, old, t) -> filter(t));
    }

    private void loadReservations() {
        masterList = FXCollections.observableArrayList(ReservationService.loadAll());
        tableReservations.setItems(masterList);
    }

    private void filter(String s) {
        if (s == null || s.isBlank()) {
            tableReservations.setItems(masterList);
            return;
        }

        String text = s.toLowerCase();

        List<Reservation> filtered = masterList.stream()
                .filter(r ->
                        r.getUsername().toLowerCase().contains(text)
                                || r.getBookTitle().toLowerCase().contains(text)
                ).collect(Collectors.toList());

        tableReservations.setItems(FXCollections.observableArrayList(filtered));
    }

    private void addReservation() {
        Dialog<Reservation> dialog = new Dialog<>();
        dialog.setTitle("New Reservation");

        ButtonType OK = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(OK, ButtonType.CANCEL);

        TextField userField = new TextField();
        ComboBox<String> bookChoice = new ComboBox<>();
        DatePicker datePick = new DatePicker(LocalDate.now());

        bookChoice.getItems().addAll(
                BookService.loadAll().stream().map(Book::getTitle).toList()
        );

        GridPane gp = new GridPane();
        gp.setHgap(10);
        gp.setVgap(10);

        gp.addRow(0, new Label("User:"), userField);
        gp.addRow(1, new Label("Book:"), bookChoice);
        gp.addRow(2, new Label("Date:"), datePick);

        dialog.getDialogPane().setContent(gp);

        dialog.setResultConverter(btn -> {
            if (btn == OK)
                return new Reservation(
                        userField.getText(),
                        bookChoice.getValue(),
                        datePick.getValue().toString(),
                        "Pending"
                );
            return null;
        });

        dialog.showAndWait().ifPresent(r -> {
            ReservationService.add(r.getUsername(), r.getBookTitle(), r.getDate());
            loadReservations();
        });
    }
}
