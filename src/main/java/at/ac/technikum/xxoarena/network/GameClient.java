package at.ac.technikum.xxoarena.network;

import java.io.BufferedReader;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;

public class GameClient implements Closeable {

    private static final int CONNECT_TIMEOUT_MS = 5000;

    private final Socket socket = new Socket();
    private final GameClientListener listener;
    private PrintWriter out;
    private volatile boolean closed;

    public GameClient(GameClientListener listener) {
        this.listener = listener;
    }

    public void connect(String host, int port) throws NetworkException {
        try {
            socket.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT_MS);
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

            Thread reader = new Thread(() -> readMessages(in), "game-client-reader");
            reader.setDaemon(true);
            reader.start();
        } catch (UnknownHostException e) {
            throw new NetworkException("Unknown host: " + host, e);
        } catch (SocketTimeoutException e) {
            throw new NetworkException("Connection to " + host + ":" + port + " timed out", e);
        } catch (IOException e) {
            throw new NetworkException("Could not connect to " + host + ":" + port, e);
        }
    }

    public void sendMove(int row, int col) {
        send(Protocol.MOVE + " " + row + " " + col);
    }

    public void sendReset() {
        send(Protocol.RESET);
    }


    public void sendChatMessage(String message) {
        if (message == null || message.isBlank()) {
            return;
        }

        send(Protocol.CHAT + " " + message.trim());
    }

    private void send(String message) {
        if (out != null && !closed) {
            out.println(message);
        }
    }

    private void readMessages(BufferedReader in) {
        try {
            String line;
            while ((line = in.readLine()) != null) {
                dispatch(line);
            }
        } catch (IOException e) {
            if (!closed) {
                System.err.println("Connection to server lost: " + e.getMessage());
            }
        } finally {
            if (!closed) {
                listener.onConnectionLost();
            }
        }
    }

    private void dispatch(String message) {
        String[] parts = message.split(" ", 2);
        String payload = parts.length > 1 ? parts[1] : "";

        switch (parts[0]) {
            case Protocol.WELCOME -> handleWelcome(payload);
            case Protocol.WAITING -> listener.onWaitingForOpponent();
            case Protocol.STATE -> handleState(payload);
            case Protocol.ERROR -> listener.onServerError(payload);
            case Protocol.OPPONENT_LEFT -> listener.onOpponentLeft();
            case Protocol.CHAT -> listener.onChatMessage(payload);
            default -> System.err.println("Unknown message from server: " + message);
        }
    }

    private void handleWelcome(String payload) {
        if (payload.equals("X") || payload.equals("O")) {
            listener.onAssigned(payload.charAt(0));
        } else {
            listener.onServerError("Invalid player mark received: " + payload);
        }
    }

    private void handleState(String payload) {
        try {
            listener.onStateChanged(Protocol.decodeState(payload));
        } catch (NetworkException e) {
            listener.onServerError(e.getMessage());
        }
    }

    @Override
    public void close() {
        closed = true;
        try {
            socket.close();
        } catch (IOException e) {
            System.err.println("Could not close connection: " + e.getMessage());
        }
    }
}
