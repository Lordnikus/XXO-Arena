package at.ac.technikum.xxoarena.network;

public interface GameClientListener {

    void onAssigned(char mark);

    void onWaitingForOpponent();

    void onStateChanged(GameState state);

    void onServerError(String message);

    void onOpponentLeft();

    void onConnectionLost();

    void onChatMessage(String message);
}
