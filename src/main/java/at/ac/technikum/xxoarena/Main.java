
package at.ac.technikum.xxoarena;

import at.ac.technikum.xxoarena.controller.GameController;
import at.ac.technikum.xxoarena.model.Game;
import at.ac.technikum.xxoarena.view.GameView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        Game game = new Game();
        GameView view = new GameView();

        new GameController(game, view);

        Scene scene = new Scene(view, 500, 550);

        stage.setTitle("XXO Arena");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
