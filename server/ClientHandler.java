package messaging.server;

import java.io.*;
import java.net.*;
import javax.crypto.SecretKey;
import messaging.util.EncryptionUtil;

public class ClientHandler implements Runnable {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String username;
    private SecretKey sharedKey;
    
    public ClientHandler(Socket socket, SecretKey sharedKey) {
        this.socket = socket;
        this.sharedKey = sharedKey;
    }
    
    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            
            // Send the shared encryption key to client
            out.println("KEY:" + EncryptionUtil.keyToString(sharedKey));
            
            // Get username
            username = in.readLine();
            System.out.println(username + " connected");
            
            // Send plain text server message
            MessagingServer.broadcast("SERVER: " + username + " joined the chat", this);
            
            // Handle messages
            String message;
            while ((message = in.readLine()) != null) {
                System.out.println(username +" Encrypted message: "+message);
                MessagingServer.broadcast(message, this);
            }
        } catch (IOException e) {
            System.out.println(username + " disconnected");
        } finally {
            cleanup();
        }
    }
    
    public void sendMessage(String message) {
        out.println(message);
    }
    
    private void cleanup() {
        try {
            MessagingServer.removeClient(this);
            MessagingServer.broadcast("SERVER: " + username + " left the chat", this);
            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}