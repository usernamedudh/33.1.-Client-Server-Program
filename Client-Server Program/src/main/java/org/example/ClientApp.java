package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ClientApp {
    public static void main(String[] args) throws Exception {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 12345;

        try (Socket socket = new Socket(host, port);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             Scanner sc = new Scanner(System.in)) {

            Thread reader = new Thread(() -> {
                String s;
                try {
                    while ((s = in.readLine()) != null) {
                        System.out.println(s);
                    }
                } catch (IOException ignored) {}
            });
            reader.setDaemon(true);
            reader.start();

            System.out.println("Connected to " + host + ":" + port + ". Type messages. 'exit' to disconnect.");
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                out.println(line);
                if ("exit".equalsIgnoreCase(line.trim())) break;
            }
        }
    }
}