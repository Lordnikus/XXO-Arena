
package at.ac.technikum.xxoarena.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class GameView extends BorderPane {

    private final Button[][] cells = new Button[3][3];
    private final Label statusLabel = new Label("Player X's turn");
    private final Button resetButton = new Button("New Game");

    public GameView() {
        createLayout();
    }

    private void createLayout() {
        Label title = new Label("XXO ARENA");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");

        statusLabel.setStyle("-fx-font-size: 18px;");

        VBox header = new VBox(15, title, statusLabel);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(25));

        setTop(header);

        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(5);
        grid.setVgap(5);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                Button button = new Button("");
                button.setPrefSize(100, 100);
                button.setStyle("-fx-font-size: 36px;");

                cells[row][col] = button;
                grid.add(button, col, row);
            }
        }

        setCenter(grid);

        VBox footer = new VBox(resetButton);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(25));

        setBottom(footer);
    }

    public Button getCellButton(int row, int col) {
        return cells[row][col];
    }

    public Button getResetButton() {
        return resetButton;
    }

    public void setCellText(int row, int col, String text) {
        cells[row][col].setText(text);
    }

    public void setStatusText(String text) {
        statusLabel.setText(text);
    }
}
