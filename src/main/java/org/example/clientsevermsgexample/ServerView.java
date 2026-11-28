package org.example.clientsevermsgexample;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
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

    @FXML
    private TextField tf_message;

    private ServerSocket serverSocket;
    private Socket clientSocket;
    private BufferedWriter writer;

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
            writer = new BufferedWriter(new OutputStreamWriter(clientSocket.getOutputStream(), StandardCharsets.UTF_8));
            showStatus("User 1 connected!");

            // Keep listening on this background thread: each line is one message from User 1.
            // readLine() waits until a message arrives, so messages show up in real time.
            BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream(), StandardCharsets.UTF_8));
            String message;
            while ((message = reader.readLine()) != null) {
                showMessage("User 1: " + message);
            }
            showStatus("User 1 disconnected.");
        } catch (IOException e) {
            // A closed socket also ends up here when this window is closed
            showStatus("Connection closed: " + e.getMessage());
        }
    }

    /** Called by the Send button or pressing Enter in the text field. */
    @FXML
    void sendMessage(ActionEvent event) {
        String message = tf_message.getText().trim();
        if (message.isEmpty()) return;
        if (writer == null) {
            showStatus("Not connected yet - waiting for User 1.");
            return;
        }
        try {
            // One message per line; the other side reads line by line
            writer.write(message);
            writer.newLine();
            writer.flush();
            showMessage("Me: " + message);
            tf_message.clear();
        } catch (IOException e) {
            showStatus("Could not send: " + e.getMessage());
        }
    }

    /** Called when the window closes: frees port 1234 so User 2 can be opened again. */
    public void close() {
        try {
            if (clientSocket != null) clientSocket.close();
            if (serverSocket != null) serverSocket.close();
        } catch (IOException ignored) {
            // already closed
        }
    }

    /** Adds a chat message to the message area (safe to call from any thread). */
    private void showMessage(String text) {
        Platform.runLater(() -> vbox_messages.getChildren().add(new Label(text)));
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
