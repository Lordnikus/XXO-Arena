
package at.ac.technikum.xxoarena;

import at.ac.technikum.xxoarena.controller.GameController;
import at.ac.technikum.xxoarena.model.Game;
import at.ac.technikum.xxoarena.view.GameView;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Main extends NetworkApp {

    @Override
    public void start(Stage stage) {
        Label title = new Label("XXO ARENA");
        title.setStyle("-fx-font-size: 30px; -fx-font-weight: bold;");

        Button offlineButton = new Button("Offline Game");
        Button onlineButton = new Button("Online Game");

        offlineButton.setPrefWidth(180);
        onlineButton.setPrefWidth(180);

        offlineButton.setOnAction(event -> startOffline(stage));
        onlineButton.setOnAction(event -> super.start(stage));

        VBox menu = new VBox(20, title, offlineButton, onlineButton);
        menu.setAlignment(Pos.CENTER);

        stage.setTitle("XXO Arena");
        stage.setScene(new Scene(menu, 420, 320));
        stage.show();
    }

    private void startOffline(Stage stage) {
        Game game = new Game();
        GameView view = new GameView();

        new GameController(game, view);

        stage.setTitle("XXO Arena - Offline");
        stage.setScene(new Scene(view, 500, 550));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
