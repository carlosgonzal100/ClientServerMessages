package org.example.clientsevermsgexample;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Shared look for both chat windows: message bubbles, status lines and auto-scrolling.
 * All methods are safe to call from any thread.
 */
public final class ChatUi {

    private ChatUi() {
    }

    /** Scrolls to the newest message whenever the message list grows. */
    public static void enableAutoScroll(ScrollPane scroll, VBox messages) {
        messages.heightProperty().addListener((obs, oldHeight, newHeight) -> scroll.setVvalue(1.0));
    }

    /**
     * Adds a chat bubble. Messages I sent are blue on the right,
     * messages from the other user are gray on the left.
     */
    public static void addMessage(VBox messages, String text, boolean sentByMe) {
        Platform.runLater(() -> {
            Label bubble = new Label(text);
            bubble.setWrapText(true);
            bubble.setMaxWidth(260);
            bubble.setStyle(sentByMe
                    ? "-fx-background-color: #1e88e5; -fx-text-fill: white; -fx-padding: 6 10; -fx-background-radius: 14;"
                    : "-fx-background-color: #e4e6eb; -fx-text-fill: black; -fx-padding: 6 10; -fx-background-radius: 14;");

            HBox row = new HBox(bubble);
            row.setPadding(new Insets(2, 8, 2, 8));
            row.setAlignment(sentByMe ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
            messages.getChildren().add(row);
        });
    }

    /** Adds a centered gray status line such as "User 1 connected!". */
    public static void addStatus(VBox messages, String text) {
        Platform.runLater(() -> {
            Label label = new Label(text);
            label.setWrapText(true);
            label.setStyle("-fx-text-fill: gray; -fx-font-style: italic; -fx-font-size: 11;");

            HBox row = new HBox(label);
            row.setPadding(new Insets(2, 8, 2, 8));
            row.setAlignment(Pos.CENTER);
            messages.getChildren().add(row);
        });
    }
}
