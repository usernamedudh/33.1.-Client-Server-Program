package org.example;

import java.net.Socket;
import java.time.Instant;

public class ActiveConnection {
    private final String name;
    private final Instant connectedAt;
    private final Socket socket;

    public ActiveConnection(String name, Instant connectedAt, Socket socket) {
        this.name = name;
        this.connectedAt = connectedAt;
        this.socket = socket;
    }

    public String getName() {
        return name;
    }

    public Instant getConnectedAt() {
        return connectedAt;
    }

    public Socket getSocket() {
        return socket;
    }
}