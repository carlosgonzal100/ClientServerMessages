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

    @FXML
    private TextField tf_message;

    private Socket socket;
    private BufferedWriter writer;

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
            writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
            showStatus("Connected to User 2!");
        } catch (IOException e) {
            showStatus("Could not connect: " + e.getMessage() + " (open User 2 first)");
            return;
        }

        try {
            // Keep listening on this background thread: each line is one message from User 2.
            // readLine() waits until a message arrives, so messages show up in real time.
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            String message;
            while ((message = reader.readLine()) != null) {
                showMessage("User 2: " + message);
            }
            showStatus("User 2 disconnected.");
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
            showStatus("Not connected to User 2.");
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

    /** Called when the window closes: disconnects from User 2. */
    public void close() {
        try {
            if (socket != null) socket.close();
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
