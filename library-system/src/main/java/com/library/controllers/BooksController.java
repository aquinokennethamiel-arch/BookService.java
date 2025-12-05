package com.library.controllers;

import com.library.models.Book;
import com.library.services.BookService;
import com.library.services.BorrowService;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

public class BooksController {

    @FXML private TableView<Book> tableBooks;
    @FXML private TableColumn<Book, String> colId;
    @FXML private TableColumn<Book, String> colTitle;
    @FXML private TableColumn<Book, String> colAuthor;
    @FXML private TableColumn<Book, String> colCover;
    @FXML private TableColumn<Book, String> colActions;

    @FXML private TextField searchField;
    @FXML private Button btnAdd;
    @FXML private Button btnRefresh;

    private ObservableList<Book> masterList;

    @FXML
    public void initialize() {

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colAuthor.setCellValueFactory(new PropertyValueFactory<>("author"));
        colCover.setCellValueFactory(new PropertyValueFactory<>("coverPath"));

        // ACTION BUTTONS (Borrow, Return, Edit, Delete)
        colActions.setCellValueFactory(param -> new SimpleStringProperty(""));
        colActions.setCellFactory(col -> new TableCell<>() {

            private final Button btnBorrow = new Button("Borrow");
            private final Button btnReturn = new Button("Return");
            private final Button btnEdit = new Button("Edit");
            private final Button btnDel = new Button("Delete");

            {
                btnBorrow.setOnAction(e -> {
                    Book b = getTableView().getItems().get(getIndex());
                    BorrowService.borrow(b.getId(), "currentUser");
                    loadBooks();
                });

                btnReturn.setOnAction(e -> {
                    Book b = getTableView().getItems().get(getIndex());
                    BorrowService.returns(b.getId());
                    loadBooks();
                });

                btnEdit.setOnAction(e -> {
                    Book b = getTableView().getItems().get(getIndex());
                    editBook(b);
                });

                btnDel.setOnAction(e -> {
                    Book b = getTableView().getItems().get(getIndex());
                    deleteBook(b);
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty) {
                    setGraphic(null);
                    return;
                }

                Book b = getTableView().getItems().get(getIndex());
                HBox box = new HBox(5);

                // Borrow or Return logic
                if (BorrowService.isBorrowed(b.getId())) {
                    box.getChildren().add(btnReturn);
                } else {
                    box.getChildren().add(btnBorrow);
                }

                box.getChildren().addAll(btnEdit, btnDel);
                setGraphic(box);
            }
        });

        loadBooks();

        btnAdd.setOnAction(e -> addBook());
        btnRefresh.setOnAction(e -> loadBooks());

        searchField.textProperty().addListener((o, old, text) -> filterBooks(text));
    }

    private void loadBooks() {
        List<Book> list = BookService.loadAll();
        masterList = FXCollections.observableArrayList(list);
        tableBooks.setItems(masterList);
    }

    private void filterBooks(String text) {
        if (text == null || text.isBlank()) {
            tableBooks.setItems(masterList);
            return;
        }

        String s = text.toLowerCase();

        List<Book> filtered = masterList.stream()
                .filter(b ->
                        b.getTitle().toLowerCase().contains(s) ||
                                b.getAuthor().toLowerCase().contains(s)
                )
                .collect(Collectors.toList());

        tableBooks.setItems(FXCollections.observableArrayList(filtered));
    }

    private void addBook() {
        Dialog<Book> dialog = bookDialog(null);
        dialog.showAndWait().ifPresent(book -> {
            BookService.addBook(book.getTitle(), book.getAuthor(), book.getCoverPath());
            loadBooks();
        });
    }

    private void editBook(Book original) {
        Dialog<Book> dialog = bookDialog(original);
        dialog.showAndWait().ifPresent(book -> {
            BookService.editBook(
                    original.getId(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getCoverPath()
            );
            loadBooks();
        });
    }

    private void deleteBook(Book b) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete \"" + b.getTitle() + "\"?",
                ButtonType.YES, ButtonType.NO);
        alert.showAndWait();

        if (alert.getResult() == ButtonType.YES) {
            BookService.deleteBook(b.getId());
            loadBooks();
        }
    }

    private Dialog<Book> bookDialog(Book base) {
        Dialog<Book> dialog = new Dialog<>();
        dialog.setTitle(base == null ? "Add Book" : "Edit Book");

        ButtonType OK = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(OK, ButtonType.CANCEL);

        TextField title = new TextField(base == null ? "" : base.getTitle());
        TextField author = new TextField(base == null ? "" : base.getAuthor());
        TextField cover = new TextField(base == null ? "" : base.getCoverPath());

        Button browse = new Button("Browse");
        browse.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg"));
            File file = fc.showOpenDialog(null);
            if (file != null)
                cover.setText(file.getAbsolutePath());
        });

        GridPane gp = new GridPane();
        gp.setHgap(10);
        gp.setVgap(10);

        gp.addRow(0, new Label("Title:"), title);
        gp.addRow(1, new Label("Author:"), author);
        gp.addRow(2, new Label("Cover:"), cover, browse);

        dialog.getDialogPane().setContent(gp);

        dialog.setResultConverter(btn -> {
            if (btn == OK)
                return new Book(
                        base == null ? "0" : base.getId(),
                        title.getText(),
                        author.getText(),
                        cover.getText()
                );
            return null;
        });

        return dialog;
    }
}
