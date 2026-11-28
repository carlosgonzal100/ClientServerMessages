package org.example.clientsevermsgexample;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.net.Socket;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for User 1's chat window. User 1 acts as the client:
 * it connects to User 2's server running on localhost.
 */
public class ClientView implements Initializable {

    @FXML
    private VBox vbox_messages;

    @FXML
    private ScrollPane sp_main;

    private Socket socket;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Connecting can take a moment, so do it off the JavaFX thread
        Thread clientThread = new Thread(this::connectToServer);
        clientThread.setDaemon(true);
        clientThread.start();
    }

    private void connectToServer() {
        try {
            showStatus("Connecting to User 2 on localhost:" + ServerView.PORT + "...");
            socket = new Socket("localhost", ServerView.PORT);
            showStatus("Connected to User 2!");
        } catch (IOException e) {
            showStatus("Could not connect: " + e.getMessage() + " (open User 2 first)");
        }
    }

    /** Adds a status line to the message area (safe to call from any thread). */
    private void showStatus(String text) {
        Platform.runLater(() -> {
            Label label = new Label(text);
            label.setStyle("-fx-text-fill: gray; -fx-font-style: italic;");
            vbox_messages.getChildren().add(label);
        });
    }
}
