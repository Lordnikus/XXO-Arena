package at.ac.technikum.xxoarena.network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

class ClientHandler extends Thread {

    private final Socket socket;
    private final char mark;
    private final GameServer server;
    private final BufferedReader in;
    private final PrintWriter out;

    ClientHandler(Socket socket, char mark, GameServer server) throws IOException {
        super("client-handler-" + mark);
        setDaemon(true);
        this.socket = socket;
        this.mark = mark;
        this.server = server;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
    }

    char getMark() {
        return mark;
    }

    synchronized void send(String message) {
        out.println(message);
    }

    @Override
    public void run() {
        try {
            String line;
            while ((line = in.readLine()) != null) {
                server.handleMessage(this, line);
            }
        } catch (IOException e) {
            if (!socket.isClosed()) {
                System.err.println("Connection to player " + mark + " lost: " + e.getMessage());
            }
        } finally {
            server.playerLeft(this);
            disconnect();
        }
    }

    void disconnect() {
        try {
            socket.close();
        } catch (IOException e) {
            System.err.println("Could not close connection to player " + mark + ": " + e.getMessage());
        }
    }
}
