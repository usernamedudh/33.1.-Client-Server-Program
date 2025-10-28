package org.example;

public class Main {
    public static void main(String[] args) throws Exception {
        if (args.length > 0 && "client".equalsIgnoreCase(args[0])) {
            String[] clientArgs = java.util.Arrays.copyOfRange(args, 1, args.length);
            ClientApp.main(clientArgs);
        } else {
            Server.main(args);
        }
    }
}
