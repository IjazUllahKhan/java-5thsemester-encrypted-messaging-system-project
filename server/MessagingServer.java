package messaging.server;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;
import javax.crypto.SecretKey;
import messaging.util.EncryptionUtil;

public class MessagingServer {
    private static final int PORT = 7000;
    private static Set<ClientHandler> clients = ConcurrentHashMap.newKeySet();
    private static SecretKey sharedKey;
    
    public static void main(String[] args) {
        try {
            // Generate shared key once for all clients
            sharedKey = EncryptionUtil.generateKey();
            System.out.println("Server started on port " + PORT);
            System.out.println("Shared key generated: " + EncryptionUtil.keyToString(sharedKey));
            
            try (ServerSocket serverSocket = new ServerSocket(PORT)) {
                while (true) {
                    Socket clientSocket = serverSocket.accept();
                    ClientHandler handler = new ClientHandler(clientSocket, sharedKey);
                    clients.add(handler);
                    new Thread(handler).start();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public static void broadcast(String message, ClientHandler sender) {
        for (ClientHandler client : clients) {
            if (client != sender) {
                client.sendMessage(message);
            }
        }
    }
    
    public static void removeClient(ClientHandler client) {
        clients.remove(client);
    }
}