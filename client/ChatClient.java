package messaging.client;

import java.io.*;
import java.net.*;
import javax.crypto.SecretKey;
import messaging.util.EncryptionUtil;
import messaging.gui.ChatClientGUI;

public class ChatClient implements Runnable {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String username;
    private SecretKey encryptionKey;
    private ChatClientGUI gui;
    
    public ChatClient(String serverIP, int port, String username, ChatClientGUI gui) throws Exception {
        this.username = username;
        this.gui = gui;
        this.socket = new Socket(serverIP, port);
        this.out = new PrintWriter(socket.getOutputStream(), true);
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        
        // Receive encryption key from server
        String keyMessage = in.readLine();
        if (keyMessage.startsWith("KEY:")) {
            String keyStr = keyMessage.substring(4);
            this.encryptionKey = EncryptionUtil.stringToKey(keyStr);
            gui.appendMessage("✓ Encryption key received from server");
        }
        
        // Send username to server
        out.println(username);
    }
    
    @Override
    public void run() {
        try {
            String message;
            while ((message = in.readLine()) != null) {
                // Try to decrypt
                try {
                    String decrypted = EncryptionUtil.decrypt(message, encryptionKey);
                    gui.appendMessage(decrypted);
                } catch (Exception e) {
                    // If decryption fails, show as plain text (server messages)
                    gui.appendMessage(message);
                }
            }
        } catch (IOException e) {
            gui.appendMessage("Connection lost");
        } finally {
            gui.connectionClosed();
        }
    }
    
    public void sendMessage(String message) {
        try {
            // Add username to message before encrypting
            String fullMessage = username + ": " + message;
            String encrypted = EncryptionUtil.encrypt(fullMessage, encryptionKey);
            out.println(encrypted);
        } catch (Exception e) {
            gui.appendMessage("Error sending message: " + e.getMessage());
        }
    }
}

