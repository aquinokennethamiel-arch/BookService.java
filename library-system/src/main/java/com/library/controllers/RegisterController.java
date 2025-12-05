package com.library.controllers;

import com.library.services.AccountService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.Node;

public class RegisterController {

    @FXML private TextField txtUser;
    @FXML private PasswordField txtPass;
    @FXML private PasswordField txtConfirm;
    @FXML private ChoiceBox<String> choiceRole;
    @FXML private Button btnCreate;
    @FXML private Button btnBack;
    @FXML private Label lblMessage;

    @FXML
    public void initialize() {
        choiceRole.getItems().addAll("user","admin");
        choiceRole.setValue("user");

        btnCreate.setOnAction(e -> create());
        btnBack.setOnAction(e -> back(e));
    }

    private void create() {
        if (txtUser.getText().isBlank() || txtPass.getText().isBlank()) {
            lblMessage.setText("Fill all fields");
            return;
        }
        if (!txtPass.getText().equals(txtConfirm.getText())) {
            lblMessage.setText("Passwords do not match");
            return;
        }
        if (AccountService.usernameExists(txtUser.getText())) {
            lblMessage.setText("Username already exists");
            return;
        }
        boolean ok = AccountService.register(choiceRole.getValue(), txtUser.getText().trim(), txtPass.getText());
        if (!ok) {
            lblMessage.setText("Registration failed");
            return;
        }
        // go back to login
        try {
            Stage st = (Stage) btnCreate.getScene().getWindow();
            FXMLLoader f = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Scene scene = new Scene(f.load());
            st.setScene(scene);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void back(javafx.event.ActionEvent e) {
        try {
            Stage st = (Stage) ((Node)e.getSource()).getScene().getWindow();
            FXMLLoader f = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Scene scene = new Scene(f.load());
            st.setScene(scene);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
