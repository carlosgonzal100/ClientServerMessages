package org.example.clientsevermsgexample;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for User 2's chat window. User 2 acts as the server:
 * it listens on localhost and waits for User 1 (the client) to connect.
 */
public class ServerView implements Initializable {

    /** Port the chat server listens on. ClientView connects to the same port. */
    public static final int PORT = 1234;

    @FXML
    private VBox vbox_messages;

    @FXML
    private ScrollPane sp_main;

    private ServerSocket serverSocket;
    private Socket clientSocket;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Waiting for a client blocks, so do it off the JavaFX thread
        Thread serverThread = new Thread(this::startServer);
        serverThread.setDaemon(true);
        serverThread.start();
    }

    private void startServer() {
        try {
            // Bind to localhost only so nothing outside this computer can connect
            serverSocket = new ServerSocket(PORT, 1, InetAddress.getLoopbackAddress());
            showStatus("Waiting for User 1 to connect on localhost:" + PORT + "...");

            clientSocket = serverSocket.accept();
            showStatus("User 1 connected!");
        } catch (IOException e) {
            showStatus("Server error: " + e.getMessage());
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
