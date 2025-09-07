package org.example.gui;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.text.Font;
import org.example.interfaces.USIMService;
import org.example.impl.USIMServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.concurrent.CompletableFuture;

public class USIMReaderController implements Initializable {
    
    private static final Logger logger = LoggerFactory.getLogger(USIMReaderController.class);
    
    @FXML
    private ComboBox<String> readerComboBox;
    
    @FXML
    private Button connectButton;
    
    @FXML
    private Button disconnectButton;
    
    @FXML
    private Button readEFsumeButton;
    
    @FXML
    private Button refreshReadersButton;
    
    @FXML
    private TextArea resultTextArea;
    
    @FXML
    private Label statusLabel;
    
    @FXML
    private ProgressIndicator progressIndicator;
    
    private USIMService usimService;
    private boolean isConnected = false;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        usimService = new USIMServiceImpl();
        setupComponents();
        refreshReaders();
        updateButtonStates();
    }
    
    private void setupComponents() {
        resultTextArea.setFont(Font.font("Consolas", 12));
        resultTextArea.setEditable(false);
        progressIndicator.setVisible(false);
        statusLabel.setText("Ready");
    }
    
    @FXML
    private void refreshReaders() {
        CompletableFuture.runAsync(() -> {
            try {
                List<String> readers = usimService.getAvailableReaders();
                Platform.runLater(() -> {
                    readerComboBox.setItems(FXCollections.observableArrayList(readers));
                    if (!readers.isEmpty()) {
                        readerComboBox.setValue(readers.get(0));
                    }
                    statusLabel.setText("Found readers: " + readers.size());
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    statusLabel.setText("Error getting readers");
                    showError("Error", "Failed to get readers: " + e.getMessage());
                });
            }
        });
    }
    
    @FXML
    private void connectToReader() {
        String selectedReader = readerComboBox.getValue();
        if (selectedReader == null || selectedReader.isEmpty()) {
            showError("Error", "Please select a reader");
            return;
        }
        
        setLoading(true);
        CompletableFuture.runAsync(() -> {
            try {
                boolean success = usimService.connectToReader(selectedReader);
                Platform.runLater(() -> {
                    setLoading(false);
                    if (success) {
                        isConnected = true;
                        statusLabel.setText("Connected: " + selectedReader);
                        updateButtonStates();
                    } else {
                        statusLabel.setText("Connection failed");
                        showError("Error", "Failed to connect");
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    setLoading(false);
                    statusLabel.setText("Connection error");
                    showError("Error", "Connection error: " + e.getMessage());
                });
            }
        });
    }
    
    @FXML
    private void disconnectFromReader() {
        CompletableFuture.runAsync(() -> {
            try {
                usimService.disconnect();
                Platform.runLater(() -> {
                    isConnected = false;
                    statusLabel.setText("Disconnected");
                    updateButtonStates();
                    resultTextArea.clear();
                });
            } catch (Exception e) {
                Platform.runLater(() -> showError("Error", "Disconnect error: " + e.getMessage()));
            }
        });
    }
    
    @FXML
    private void readEFsume() {
        if (!isConnected) {
            showError("Error", "Please connect first");
            return;
        }
        
        setLoading(true);
        resultTextArea.clear();
        resultTextArea.appendText("Reading EFsume...\n");
        
        CompletableFuture.runAsync(() -> {
            try {
                String result = usimService.readEFsume();
                Platform.runLater(() -> {
                    setLoading(false);
                    if (result != null && !result.isEmpty()) {
                        resultTextArea.setText(result);
                        statusLabel.setText("EFsume read successfully");
                    } else {
                        resultTextArea.setText("Failed to read EFsume");
                        statusLabel.setText("Read error");
                        showError("Error", "Failed to read EFsume");
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    setLoading(false);
                    resultTextArea.setText("Error: " + e.getMessage());
                    statusLabel.setText("Read error");
                    showError("Error", "Read error: " + e.getMessage());
                });
            }
        });
    }
    
    private void updateButtonStates() {
        connectButton.setDisable(isConnected);
        disconnectButton.setDisable(!isConnected);
        readEFsumeButton.setDisable(!isConnected);
        readerComboBox.setDisable(isConnected);
    }
    
    private void setLoading(boolean loading) {
        progressIndicator.setVisible(loading);
        connectButton.setDisable(loading || isConnected);
        disconnectButton.setDisable(loading || !isConnected);
        readEFsumeButton.setDisable(loading || !isConnected);
        refreshReadersButton.setDisable(loading);
    }
    
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}