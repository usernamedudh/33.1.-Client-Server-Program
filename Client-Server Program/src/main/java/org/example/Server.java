package org.example;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class Server {
    private final int port;
    private final ServerSocket serverSocket;
    private final Map<String, ActiveConnection> active = new ConcurrentHashMap<>();
    private final AtomicInteger counter = new AtomicInteger(0);
    private final ExecutorService exec = Executors.newCachedThreadPool();

    public Server(int port) throws IOException {
        this.port = port;
        this.serverSocket = new ServerSocket(port);
    }

    public void start() {
        System.out.println("[SERVER] Listening on port " + port);
        try {
            while (!serverSocket.isClosed()) {
                Socket socket = serverSocket.accept();
                String name = "client-" + counter.incrementAndGet();
                ActiveConnection ac = new ActiveConnection(name, Instant.now(), socket);
                active.put(name, ac);
                System.out.println("[SERVER] " + name + " успішно підключився");
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                out.println("[SERVER] Welcome " + name);
                exec.submit(new ClientHandler(this, ac));
            }
        } catch (IOException e) {
            System.out.println("[SERVER] accept error: " + e.getMessage());
        } finally {
            shutdown();
        }
    }

    public void remove(String name) {
        active.remove(name);
        System.out.println("[SERVER] " + name + " відключився");
    }

    public void shutdown() {
        try {
            serverSocket.close();
        } catch (IOException ignored) {}
        exec.shutdownNow();
        active.values().forEach(ac -> {
            try { ac.getSocket().close(); } catch (IOException ignored) {}
        });
    }

    public static void main(String[] args) throws Exception {
        int port = 12345;
        if (args.length > 0) {
            try { port = Integer.parseInt(args[0]); } catch (NumberFormatException ignored) {}
        }
        new Server(port).start();
    }
}