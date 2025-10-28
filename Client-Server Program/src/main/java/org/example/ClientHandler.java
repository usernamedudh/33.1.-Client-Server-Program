package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private final Server server;
    private final ActiveConnection conn;

    public ClientHandler(Server server, ActiveConnection conn) {
        this.server = server;
        this.conn = conn;
    }

    @Override
    public void run() {
        Socket socket = conn.getSocket();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            String line;
            while ((line = in.readLine()) != null) {
                String cmd = line.trim();
                if ("exit".equalsIgnoreCase(cmd)) {
                    out.println("[SERVER] Bye");
                    break;
                } else {
                    out.println("[SERVER] Echo: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("[SERVER] Connection error (" + conn.getName() + "): " + e.getMessage());
        } finally {
            server.remove(conn.getName());
            try { socket.close(); } catch (IOException ignored) {}
        }
    }
}