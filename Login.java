package chatclientfx;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Login extends Application {

    @Override
    public void start(Stage stage) {
        Label title = new Label("Chat Login");
        title.setFont(new Font("Arial", 28));
        title.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        TextField username = new TextField();
        username.setPromptText("Enter Username");
        username.setPrefWidth(250);
        username.setStyle("-fx-background-radius: 10;" + "-fx-padding: 10;" + "-fx-font-size: 14;");
        PasswordField password = new PasswordField();
        password.setPromptText("Enter Password");
        password.setPrefWidth(250);
        password.setStyle("-fx-background-radius: 10;" + "-fx-padding: 10;" + "-fx-font-size: 14;");
        Button loginBtn = new Button("Login");
        loginBtn.setPrefWidth(250);
        loginBtn.setStyle("-fx-background-color: #00b894;" + "-fx-text-fill: white;" + "-fx-font-size: 16;" + "-fx-font-weight: bold;" + "-fx-background-radius: 10;" + "-fx-padding: 10;");
        Label status = new Label();
        status.setStyle("-fx-text-fill: white;");
        loginBtn.setOnAction(e -> {
            try {
                Connection conn = DBConnection.connect();
                if (conn == null) {
                    status.setText("Database connection failed!");
                    return;
                }
                String sql = "SELECT * FROM users1 WHERE username=? AND password=?";
                PreparedStatement pst = conn.prepareStatement(sql);
                pst.setString(1, username.getText());
                pst.setString(2, password.getText());
                ResultSet rs = pst.executeQuery();
                if (rs.next()) {
                    status.setText("Login Successful!");
                    String user = username.getText();
                    ChatClientFX.setUsername(user);
                    ChatClientFX chat = new ChatClientFX();
                    chat.start(new Stage());
                    stage.close();
                } else {
                    status.setText("Invalid Credentials!");
                }
            } catch (Exception ex) {
                status.setText("Login Error!");
                ex.printStackTrace();
            }
        });
        VBox root = new VBox(20);
        root.getChildren().addAll(title, username, password, loginBtn, status);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #2d3436, #000000);");
        Scene scene = new Scene(root, 420, 420);
        stage.setTitle(" Chat Login");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
