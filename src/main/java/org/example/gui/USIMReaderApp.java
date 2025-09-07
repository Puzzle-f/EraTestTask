package org.example.gui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class USIMReaderApp extends Application {

    private static final Logger logger = LoggerFactory.getLogger(USIMReaderApp.class);

    @Override
    public void start(Stage primaryStage) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/usim_reader.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 800, 600);

            primaryStage.setTitle("USIM Reader - EFsume File Reader");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(600);
            primaryStage.setMinHeight(400);

            primaryStage.setOnCloseRequest(event -> System.exit(0));

            primaryStage.show();
            logger.info("Application started");

        } catch (Exception e) {
            logger.error("Failed to start application", e);
            showErrorDialog("Error", "Failed to start application: " + e.getMessage());
        }
    }

    private void showErrorDialog(String title, String message) {
        try {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        } catch (Exception e) {
            System.err.println(title + ": " + message);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
