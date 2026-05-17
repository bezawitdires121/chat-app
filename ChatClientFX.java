package chatclientfx;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.*;
import java.net.Socket;

public class ChatClientFX extends Application {

    DataInputStream in;
    DataOutputStream out;
    Socket socket;
TextArea chatArea = new TextArea();
    TextField inputField = new TextField();

    ListView<String> userList = new ListView<>();

    static String username;

    private boolean privateMode = false;
    private String privateRecipient = null;
    private Label statusLabel = new Label();
    private Label chatModeLabel = new Label("Mode: Group chat");

    public static void setUsername(String user) {
        username = user;
    }

    @Override
    public void start(Stage stage) {

        // ===== TITLE =====
        Label title = new Label("Chat Room");

        title.setFont(new Font("Arial", 24));

        title.setStyle("-fx-text-fill: white;" +
                "-fx-font-weight: bold;"
        );

        // ===== ACTIVE USERS LABEL =====
        Label usersLabel = new Label("Active Users");

        usersLabel.setStyle(
                "-fx-text-fill: #00cec9;" +
                "-fx-font-size: 16;" + "-fx-font-weight: bold;"
        );

        // ===== USER LIST =====
        userList.setPrefHeight(260);
        userList.setPrefWidth(180);

        userList.setStyle(
                "-fx-control-inner-background: #2d3436;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 10;"
        );

        // ===== CHAT AREA =====
        chatArea.setEditable(false);
        chatArea.setWrapText(true);

        chatArea.setStyle(
                "-fx-control-inner-background: #1e272e;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14;" +
                "-fx-background-radius: 10;"
        );

        // ===== INPUT FIELD =====
        inputField.setPromptText("Type a message...");

        inputField.setStyle(
                "-fx-background-radius: 20;" +
                "-fx-padding: 12;" +
                "-fx-font-size: 14;"
        );

        // ===== SEND BUTTON =====
        Button sendButton = new Button("Send");

        sendButton.setStyle(
                "-fx-background-color: #00b894;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 10;"
        );

        sendButton.setPrefWidth(120);

        // ===== FILE BUTTON =====
Button fileButton = new Button("Send File");

        fileButton.setStyle(
                "-fx-background-color: #0984e3;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 10;"
        );

        fileButton.setPrefWidth(120);

        Button groupButton = new Button("Group Chat");
        Button privateButton = new Button("Private Chat");

        groupButton.setStyle(
                "-fx-background-color: #00b894;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 13;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 10;"
        );

        privateButton.setStyle(
                "-fx-background-color: #6c5ce7;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 13;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 10;"
        );

        groupButton.setPrefWidth(100);
        privateButton.setPrefWidth(100);

        chatModeLabel.setStyle(
                "-fx-text-fill: #dfe6e9;" +
                "-fx-font-size: 13;" +
                "-fx-font-weight: bold;"
        );

        statusLabel.setStyle(
                "-fx-text-fill: #dfe6e9;" +
                "-fx-font-size: 12;"
        );

        // ===== BUTTON BOX =====
        HBox buttonBox = new HBox(10, sendButton, fileButton);
        buttonBox.setAlignment(Pos.CENTER);

        HBox modeBox = new HBox(10, groupButton, privateButton);
        modeBox.setAlignment(Pos.CENTER);

        VBox leftPane = new VBox(15, usersLabel, userList, modeBox, chatModeLabel, statusLabel);
        leftPane.setPadding(new Insets(15));
        leftPane.setPrefWidth(220);
        leftPane.setStyle(
                "-fx-background-color: #2d3436;" +
                "-fx-background-radius: 15;"
        );

        VBox.setVgrow(userList, Priority.ALWAYS);
        VBox.setVgrow(chatArea, Priority.ALWAYS);

        VBox mainPane = new VBox(15, chatArea, inputField, buttonBox);
        mainPane.setPadding(new Insets(15));
        mainPane.setStyle(
                "-fx-background-color: #1e272e;" +
                "-fx-background-radius: 15;"
        );

        HBox root = new HBox(15, leftPane, mainPane);
        root.setPadding(new Insets(20));
        root.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #2d3436, #000000);"
        );

        Scene scene = new Scene(root, 760, 620);

        stage.setTitle("Chat - " + username);
        stage.setScene(scene);
        stage.show();

        // ===== CHAT MODE ACTIONS =====
        userList.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            privateRecipient = newVal;
            if (newVal != null && newVal.equals(username)) {
                statusLabel.setText("Cannot send private message to yourself.");
                privateRecipient = null;
            } else if (newVal != null) {
                statusLabel.setText("Selected user: " + newVal);
                if (privateMode) {
                    chatModeLabel.setText("Mode: Private: " + privateRecipient);
                }
            }
        });

        groupButton.setOnAction(e -> {
            privateMode = false;
            chatModeLabel.setText("Mode: Group chat");
            statusLabel.setText("Group chat selected.");
        });

        privateButton.setOnAction(e -> {
            if (privateRecipient == null) {
                statusLabel.setText("Select another user first.");
                return;
            }
            privateMode = true;
            chatModeLabel.setText("Mode: Private: " + privateRecipient);
            statusLabel.setText("Private chat enabled with " + privateRecipient);
        });

        // ===== CONNECT =====
        connectToServer();

        // ===== BUTTON ACTIONS ====
        sendButton.setOnAction(e -> sendMessage());

        fileButton.setOnAction(e -> {

            FileChooser fc = new FileChooser();

            File file = fc.showOpenDialog(stage);

            if (file != null) {

                sendFile(file);

            }

        });

    }

    // ================= CONNECT =================

private void connectToServer() {

        try {

            socket = new Socket("localhost", 5000);
            in = new DataInputStream(socket.getInputStream());

            out = new DataOutputStream(socket.getOutputStream());

            out.writeUTF(username);

            Platform.runLater(() ->
                    chatArea.appendText(
                            "Connected as " + username + "\n"

)
            );

            Thread t = new Thread(() -> {

                try {

                    while (true) {

                        String type = in.readUTF();

                        // ===== TEXT =====
                        if (type.equals("TEXT")) {

                            String sender = in.readUTF();
                            String msg = in.readUTF();

                            Platform.runLater(() ->
                                    chatArea.appendText(
                                            sender + ": " + msg + "\n"
                                    )
                            );

                        }

                        // ===== PRIVATE =====
                        else if (type.equals("PRIVATE")) {

                            String sender = in.readUTF();
                            String recipient = in.readUTF();
                            String msg = in.readUTF();

                            Platform.runLater(() -> {
                                if (sender.equals(username)) {
                                    chatArea.appendText( recipient + ": " + msg + "\n");
                                } else {
                                    chatArea.appendText(sender +": " + msg + "\n");
                                }
                            });

                        }

                        // ===== FILE =====
                        else if (type.equals("FILE")) {

                            String sender = in.readUTF();

                            String fileName = in.readUTF();

Platform.runLater(() ->
                                    chatArea.appendText(
                                            sender +
                                            " sent file: " +
                                            fileName +
                                            "\n"
                                    )
                            );

                        }

                        // ===== USERS =====
                        else if (type.equals("USERS")) {

                            int size = in.readInt();

Platform.runLater(() ->
                                    userList.getItems().clear()
                            );

                            for (int i = 0; i < size; i++) {

                                String user = in.readUTF();

                                Platform.runLater(() ->
                                        userList.getItems().add(user)
                                );

                            }

                        }

                    }
} catch (Exception e) {

                    Platform.runLater(() ->
                            chatArea.appendText("Disconnected\n")
                    );

                }

            });

            t.setDaemon(true);

            t.start();

        } catch (Exception e) {

            chatArea.appendText("Connection failed\n");

        }

    }

    // ================= SEND MESSAGE =================

    private void sendMessage() {

        String msg = inputField.getText();

        if (!msg.trim().isEmpty()) {

            try {

                if (privateMode && privateRecipient != null && !privateRecipient.equals(username)) {
                    out.writeUTF("PRIVATE");
                    out.writeUTF(username);
                    out.writeUTF(privateRecipient);
                    out.writeUTF(msg);
                } else {
                    out.writeUTF("TEXT");
                    out.writeUTF(username);
                    out.writeUTF(msg);
                }

                out.flush();

                inputField.clear();

            } catch (Exception e) {

                chatArea.appendText("Send failed\n");

            }

        }

    }

    // ================= SEND FILE =================

    private void sendFile(File file) {

        try {

            out.writeUTF("FILE");

            out.writeUTF(username);

            out.writeUTF(file.getName());

            out.writeLong(file.length());

            FileInputStream fis =
                    new FileInputStream(file);

            byte[] buffer = new byte[4096];

            int r;

            while ((r = fis.read(buffer)) != -1) {

                out.write(buffer, 0, r);

            }

            fis.close();

            out.flush();

            Platform.runLater(() ->
                    chatArea.appendText(
                            "File sent: " +
                            file.getName() +
                            "\n"
                    )
            );

        } catch (Exception e) {

            chatArea.appendText("File failed\n");

        }

    }

    public static void main(String[] args) {

        launch(args);

    }

}
