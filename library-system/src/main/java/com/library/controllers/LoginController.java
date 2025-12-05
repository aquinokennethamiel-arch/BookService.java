package com.library.controllers;

import com.library.Main;
import com.library.models.Account;
import com.library.services.AccountService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.Node;

public class LoginController {

    @FXML private TextField txtUser;
    @FXML private PasswordField txtPass;
    @FXML private Button btnLogin;
    @FXML private Button btnRegister;
    @FXML private Label lblMessage;

    @FXML
    public void initialize() {
        btnLogin.setOnAction(e -> login());
        btnRegister.setOnAction(e -> openRegister(e));
    }

    private void login() {
        String u = txtUser.getText().trim();
        String p = txtPass.getText();

        Account acc = AccountService.authenticate(u, p);

        if (acc == null) {
            lblMessage.setText("Invalid username or password");
            return;
        }

        lblMessage.setText("");
        // open dashboard
        Main.openDashboard();
        // close current window
        Stage st = (Stage) btnLogin.getScene().getWindow();
        st.close();
    }

    private void openRegister(javafx.event.ActionEvent e) {
        try {
            Stage st = (Stage) ((Node)e.getSource()).getScene().getWindow();
            FXMLLoader f = new FXMLLoader(getClass().getResource("/fxml/register.fxml"));
            Scene scene = new Scene(f.load());
            st.setScene(scene);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
