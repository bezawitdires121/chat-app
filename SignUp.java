package chatclientfx;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class SignUp extends Application {

    @Override
    public void start(Stage stage) {

        TextField userId = new TextField();
        userId.setPromptText("User ID");

        TextField fullName = new TextField();
        fullName.setPromptText("Full Name");

        TextField email = new TextField();
        email.setPromptText("Email");

        TextField username = new TextField();
        username.setPromptText("Username");

        PasswordField password = new PasswordField();
        password.setPromptText("Password");

        Button signupBtn = new Button("Sign Up");
        Label status = new Label();

        VBox root = new VBox(10,
                userId, fullName, email, username, password, signupBtn, status
        );

        // ================= STYLING =================

        root.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #2d3436, #000000);" +
                "-fx-padding: 20;"
        );

        userId.setStyle("-fx-background-radius: 10; -fx-padding: 10; -fx-font-size: 14;");
        fullName.setStyle("-fx-background-radius: 10; -fx-padding: 10; -fx-font-size: 14;");
        email.setStyle("-fx-background-radius: 10; -fx-padding: 10; -fx-font-size: 14;");
        username.setStyle("-fx-background-radius: 10; -fx-padding: 10; -fx-font-size: 14;");
        password.setStyle("-fx-background-radius: 10; -fx-padding: 10; -fx-font-size: 14;");

        signupBtn.setStyle(
                "-fx-background-color: #00b894;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 15;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 10;"
        );

        signupBtn.setPrefHeight(40);

        status.setStyle(
                "-fx-text-fill: white;" +
                "-fx-font-size: 13;"
        );

        // ================= ACTION =================

        signupBtn.setOnAction(e -> {

            if (userId.getText().isEmpty()
                    || fullName.getText().isEmpty()
                    || email.getText().isEmpty()
                    || username.getText().isEmpty()
                    || password.getText().isEmpty()) {

                status.setText("Please fill all fields!");
                return;
            }

            try {
                Connection conn = DBConnection.connect();

                if (conn == null) {
                    status.setText("Database connection failed!");
                    return;
                }

                String sql =
                        "INSERT INTO users1(user_id, full_name, email, username, password) VALUES(?, ?, ?, ?, ?)";

                PreparedStatement pst = conn.prepareStatement(sql);

                pst.setInt(1, Integer.parseInt(userId.getText()));
                pst.setString(2, fullName.getText());
                pst.setString(3, email.getText());
                pst.setString(4, username.getText());
                pst.setString(5, password.getText());

                pst.executeUpdate();

                status.setText("User Registered Successfully!");

                userId.clear();
                fullName.clear();
                email.clear();
                username.clear();
                password.clear();

            } catch (Exception ex) {
                status.setText("Signup Failed: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        Scene scene = new Scene(root, 350, 400);

        stage.setTitle("Sign Up");

        stage.setScene(scene);

        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}