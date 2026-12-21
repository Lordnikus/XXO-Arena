package at.ac.technikum.xxoarena;

import at.ac.technikum.xxoarena.controller.ComputerGameController;
import at.ac.technikum.xxoarena.model.Difficulty;
import at.ac.technikum.xxoarena.model.Game;
import at.ac.technikum.xxoarena.view.GameView;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class ComputerGameApp extends Application {

    @Override
    public void start(Stage stage) {
        Label title = new Label("Choose difficulty");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        Button easyButton = new Button("Easy");
        Button hardButton = new Button("Hard");

        easyButton.setPrefWidth(180);
        hardButton.setPrefWidth(180);

        easyButton.setOnAction(event -> startGame(stage, Difficulty.EASY));
        hardButton.setOnAction(event -> startGame(stage, Difficulty.HARD));

        VBox menu = new VBox(20, title, easyButton, hardButton);
        menu.setAlignment(Pos.CENTER);

        stage.setTitle("XXO Arena - vs Computer");
        stage.setScene(new Scene(menu, 420, 320));
        stage.show();
    }

    private void startGame(Stage stage, Difficulty difficulty) {
        Game game = new Game();
        GameView view = new GameView();

        new ComputerGameController(game, view, difficulty);

        stage.setTitle("XXO Arena - vs Computer (" + difficulty + ")");
        stage.setScene(new Scene(view, 500, 550));
    }
}
