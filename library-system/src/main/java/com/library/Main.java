package com.library;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        try {
            // Correct path for your project (src/main/resources/fxml/)
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/login.fxml")
            );

            Scene scene = new Scene(loader.load());
            stage.setTitle("Library Login");
            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {
            e.printStackTrace(); // show errors instead of hiding them
        }
    }

    public static void openDashboard() {
        try {
            Stage stage = new Stage();
            FXMLLoader loader = new FXMLLoader(
                    Main.class.getResource("/fxml/dashboard.fxml")
            );

            Scene scene = new Scene(loader.load());
            stage.setTitle("Library Dashboard");
            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch();
    }
}
