package at.ac.technikum.xxoarena.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class NetworkSetupView extends VBox {

    private final TextField hostField = new TextField("localhost");
    private final TextField portField = new TextField();
    private final Button hostButton = new Button("Host Game");
    private final Button joinButton = new Button("Join Game");
    private final Label messageLabel = new Label();

    public NetworkSetupView(int defaultPort) {
        portField.setText(String.valueOf(defaultPort));
        createLayout();
    }

    private void createLayout() {
        Label title = new Label("XXO ARENA - ONLINE");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setAlignment(Pos.CENTER);
        form.addRow(0, new Label("Host:"), hostField);
        form.addRow(1, new Label("Port:"), portField);

        HBox buttons = new HBox(10, hostButton, joinButton);
        buttons.setAlignment(Pos.CENTER);

        messageLabel.setWrapText(true);

        setSpacing(20);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(25));
        getChildren().addAll(title, form, buttons, messageLabel);
    }

    public String getHost() {
        return hostField.getText().trim();
    }

    public String getPortText() {
        return portField.getText().trim();
    }

    public Button getHostButton() {
        return hostButton;
    }

    public Button getJoinButton() {
        return joinButton;
    }

    public void setBusy(boolean busy) {
        hostButton.setDisable(busy);
        joinButton.setDisable(busy);
        hostField.setDisable(busy);
        portField.setDisable(busy);
    }

    public void showInfo(String message) {
        messageLabel.setStyle("-fx-text-fill: black;");
        messageLabel.setText(message);
    }

    public void showError(String message) {
        messageLabel.setStyle("-fx-text-fill: red;");
        messageLabel.setText(message);
    }
}
