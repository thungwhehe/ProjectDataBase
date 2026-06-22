package view;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class StartView {

    private Button startButton = new Button("BẮT ĐẦU");

    public Parent getView() {
        VBox layout = new VBox(30);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(50));
        layout.setStyle("-fx-background-color: linear-gradient(to bottom, #667eea, #764ba2);");

        Label titleLabel = new Label("HỆ THỐNG QUẢN LÝ");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        titleLabel.setStyle("-fx-text-fill: white;");

        Label subtitleLabel = new Label("KÝ TÚC XÁ HUST");
        subtitleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        subtitleLabel.setStyle("-fx-text-fill: white;");

        startButton.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        startButton.setStyle("-fx-background-color: white; -fx-text-fill: #667eea; " +
                "-fx-padding: 15 50 15 50; -fx-cursor: hand;");
        startButton.setOnMouseEntered(e ->
                startButton.setStyle("-fx-background-color: #f0f0f0; -fx-text-fill: #764ba2; " +
                        "-fx-padding: 15 50 15 50; -fx-cursor: hand;"));
        startButton.setOnMouseExited(e ->
                startButton.setStyle("-fx-background-color: white; -fx-text-fill: #667eea; " +
                        "-fx-padding: 15 50 15 50; -fx-cursor: hand;"));

        layout.getChildren().addAll(titleLabel, subtitleLabel, startButton);

        return layout;
    }

    public void setStartAction(EventHandler<ActionEvent> event) {
        startButton.setOnAction(event);
    }
}
