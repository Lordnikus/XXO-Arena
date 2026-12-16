package at.ac.technikum.xxoarena;

import at.ac.technikum.xxoarena.controller.NetworkGameController;
import at.ac.technikum.xxoarena.network.GameServer;
import at.ac.technikum.xxoarena.network.NetworkException;
import at.ac.technikum.xxoarena.view.GameView;
import at.ac.technikum.xxoarena.view.NetworkSetupView;
import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class NetworkApp extends Application {

    private static final int DEFAULT_PORT = 5555;

    private Stage stage;
    private NetworkSetupView setupView;
    private GameServer server;
    private NetworkGameController controller;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        setupView = new NetworkSetupView(DEFAULT_PORT);
        setupView.getHostButton().setOnAction(event -> hostGame());
        setupView.getJoinButton().setOnAction(event -> joinGame());

        stage.setTitle("XXO Arena - Online");
        stage.setScene(new Scene(setupView, 420, 320));
        stage.show();
    }

    private void hostGame() {
        try {
            int port = parsePort(setupView.getPortText());
            server = new GameServer(port);
            server.start();
            connect("localhost", port);
        } catch (NetworkException e) {
            stopServer();
            setupView.showError(e.getMessage());
        }
    }

    private void joinGame() {
        try {
            int port = parsePort(setupView.getPortText());
            if (setupView.getHost().isEmpty()) {
                throw new NetworkException("Please enter a host");
            }
            connect(setupView.getHost(), port);
        } catch (NetworkException e) {
            setupView.showError(e.getMessage());
        }
    }

    private void connect(String host, int port) {
        GameView gameView = new GameView(true);
        NetworkGameController gameController = new NetworkGameController(gameView);

        Task<Void> connectTask = new Task<>() {
            @Override
            protected Void call() throws NetworkException {
                gameController.connect(host, port);
                return null;
            }
        };

        connectTask.setOnSucceeded(event -> {
            controller = gameController;
            stage.setScene(new Scene(gameView, 750, 550));
        });
        connectTask.setOnFailed(event -> {
            stopServer();
            setupView.setBusy(false);
            setupView.showError(connectTask.getException().getMessage());
        });

        setupView.setBusy(true);
        setupView.showInfo("Connecting to " + host + ":" + port + "...");

        Thread connectThread = new Thread(connectTask, "connect");
        connectThread.setDaemon(true);
        connectThread.start();
    }

    private int parsePort(String text) throws NetworkException {
        try {
            int port = Integer.parseInt(text);
            if (port < 1024 || port > 65535) {
                throw new NetworkException("Port must be between 1024 and 65535");
            }
            return port;
        } catch (NumberFormatException e) {
            throw new NetworkException("Invalid port: " + text, e);
        }
    }

    private void stopServer() {
        if (server != null) {
            server.close();
            server = null;
        }
    }

    @Override
    public void stop() {
        if (controller != null) {
            controller.disconnect();
        }
        stopServer();
    }
}
