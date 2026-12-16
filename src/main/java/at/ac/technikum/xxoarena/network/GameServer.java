package at.ac.technikum.xxoarena.network;

import at.ac.technikum.xxoarena.model.Game;
import at.ac.technikum.xxoarena.model.GameStatus;

import java.io.Closeable;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class GameServer implements Runnable, Closeable {

    private static final int MAX_PLAYERS = 2;

    private final int port;
    private final Game game = new Game();
    private final List<ClientHandler> players = new CopyOnWriteArrayList<>();
    private ServerSocket serverSocket;
    private volatile boolean running;

    public GameServer(int port) {
        this.port = port;
    }

    public void start() throws NetworkException {
        try {
            serverSocket = new ServerSocket(port);
        } catch (IOException e) {
            throw new NetworkException("Port " + port + " is already in use", e);
        }
        running = true;
        Thread acceptThread = new Thread(this, "game-server");
        acceptThread.setDaemon(true);
        acceptThread.start();
    }

    @Override
    public void run() {
        try {
            while (running && players.size() < MAX_PLAYERS) {
                Socket socket = serverSocket.accept();
                addPlayer(socket);
            }
            closeServerSocket();
        } catch (IOException e) {
            if (running) {
                System.err.println("Server stopped unexpectedly: " + e.getMessage());
                close();
            }
        }
    }

    private synchronized void addPlayer(Socket socket) throws IOException {
        char mark = players.isEmpty() ? 'X' : 'O';
        ClientHandler player = new ClientHandler(socket, mark, this);
        players.add(player);
        player.start();
        player.send(Protocol.WELCOME + " " + mark);

        if (players.size() < MAX_PLAYERS) {
            player.send(Protocol.WAITING);
        } else {
            game.reset();
            broadcast(Protocol.encodeState(game));
        }
    }

    synchronized void handleMessage(ClientHandler player, String message) {
        String[] parts = message.trim().split(" ");
        switch (parts[0]) {
            case Protocol.MOVE -> handleMove(player, parts);
            case Protocol.RESET -> handleReset(player);
            case Protocol.CHAT -> handleChat(player, message);
            default -> player.send(Protocol.ERROR + " Unknown command: " + parts[0]);
        }
    }

    private void handleChat(ClientHandler player, String message) {
        if (players.size() < MAX_PLAYERS) {
            player.send(Protocol.ERROR + " Waiting for opponent");
            return;
        }

        String text = message.substring(Protocol.CHAT.length()).trim();

        if (text.isEmpty()) {
            return;
        }

        broadcast(Protocol.CHAT + " " + player.getMark() + " " + text);
    }


    private void handleMove(ClientHandler player, String[] parts) {
        if (players.size() < MAX_PLAYERS) {
            player.send(Protocol.ERROR + " Waiting for opponent");
            return;
        }
        if (game.getStatus() != GameStatus.IN_PROGRESS) {
            player.send(Protocol.ERROR + " Game is already over");
            return;
        }
        if (player.getMark() != game.getCurrentPlayer()) {
            player.send(Protocol.ERROR + " Not your turn");
            return;
        }
        if (parts.length != 3) {
            player.send(Protocol.ERROR + " Invalid move format");
            return;
        }

        try {
            int row = Integer.parseInt(parts[1]);
            int col = Integer.parseInt(parts[2]);
            if (game.makeMove(row, col)) {
                broadcast(Protocol.encodeState(game));
            } else {
                player.send(Protocol.ERROR + " Invalid move");
            }
        } catch (NumberFormatException e) {
            player.send(Protocol.ERROR + " Invalid move format");
        }
    }

    private void handleReset(ClientHandler player) {
        if (players.size() < MAX_PLAYERS) {
            player.send(Protocol.ERROR + " Waiting for opponent");
            return;
        }
        game.reset();
        broadcast(Protocol.encodeState(game));
    }

    synchronized void playerLeft(ClientHandler player) {
        if (!players.remove(player)) {
            return;
        }
        broadcast(Protocol.OPPONENT_LEFT);
        close();
    }

    private void broadcast(String message) {
        for (ClientHandler player : players) {
            player.send(message);
        }
    }

    @Override
    public void close() {
        running = false;
        for (ClientHandler player : players) {
            player.disconnect();
        }
        players.clear();
        closeServerSocket();
    }

    private void closeServerSocket() {
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (IOException e) {
                System.err.println("Could not close server socket: " + e.getMessage());
            }
        }
    }
}
