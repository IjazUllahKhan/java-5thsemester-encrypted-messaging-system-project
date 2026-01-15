package messaging.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import messaging.client.ChatClient;

public class ChatClientGUI extends JFrame {
    private JPanel contentPane;
    private JTextField txtUsername;
    private JTextField txtMessage;
    private JTextArea txtAreaChat;
    private JButton btnConnect;
    private JButton btnSend;
    private JTextField txtServerIP;
    private ChatClient client;
    
    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                ChatClientGUI frame = new ChatClientGUI();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
    
    public ChatClientGUI() {
        setTitle("Encrypted Messaging System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 600, 500);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(new BorderLayout(0, 0));
        
        // Top Panel - Connection
        JPanel panelTop = new JPanel();
        contentPane.add(panelTop, BorderLayout.NORTH);
        panelTop.setLayout(new FlowLayout(FlowLayout.LEFT));
        
        JLabel lblServer = new JLabel("Server IP:");
        panelTop.add(lblServer);
        
        txtServerIP = new JTextField("localhost");
        panelTop.add(txtServerIP);
        txtServerIP.setColumns(10);
        
        JLabel lblUsername = new JLabel("Username:");
        panelTop.add(lblUsername);
        
        txtUsername = new JTextField();
        panelTop.add(txtUsername);
        txtUsername.setColumns(10);
        
        btnConnect = new JButton("Connect");
        panelTop.add(btnConnect);
        
        // Center Panel - Chat Area
        JPanel panelCenter = new JPanel();
        contentPane.add(panelCenter, BorderLayout.CENTER);
        panelCenter.setLayout(new BorderLayout(0, 0));
        
        JScrollPane scrollPane = new JScrollPane();
        panelCenter.add(scrollPane, BorderLayout.CENTER);
        
        txtAreaChat = new JTextArea();
        txtAreaChat.setEditable(false);
        txtAreaChat.setFont(new Font("Monospaced", Font.PLAIN, 12));
        scrollPane.setViewportView(txtAreaChat);
        
        // Bottom Panel - Message Input
        JPanel panelBottom = new JPanel();
        contentPane.add(panelBottom, BorderLayout.SOUTH);
        panelBottom.setLayout(new BorderLayout(0, 0));
        
        txtMessage = new JTextField();
        txtMessage.setEnabled(false);
        panelBottom.add(txtMessage, BorderLayout.CENTER);
        txtMessage.setColumns(10);
        
        btnSend = new JButton("Send");
        btnSend.setEnabled(false);
        panelBottom.add(btnSend, BorderLayout.EAST);
        
        // Event Listeners
        btnConnect.addActionListener(e -> connect());
        
        btnSend.addActionListener(e -> sendMessage());
        
        txtMessage.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    sendMessage();
                }
            }
        });
    }
    
    private void connect() {
        String username = txtUsername.getText().trim();
        String serverIP = txtServerIP.getText().trim();
        
        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a username");
            return;
        }
        
        try {
            client = new ChatClient(serverIP, 7000, username, this);
            new Thread(client).start();
            
            btnConnect.setEnabled(false);
            txtUsername.setEnabled(false);
            txtServerIP.setEnabled(false);
            txtMessage.setEnabled(true);
            btnSend.setEnabled(true);
            txtMessage.requestFocus();
            
            appendMessage("Connected to server as " + username);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Connection failed: " + ex.getMessage());
        }
    }
    
    private void sendMessage() {
        String message = txtMessage.getText().trim();
        if (!message.isEmpty() && client != null) {
        	appendMessage("Me: " + message);
            client.sendMessage(message);
            txtMessage.setText("");
        }
    }
    
    public void appendMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            txtAreaChat.append(message + "\n");
            txtAreaChat.setCaretPosition(txtAreaChat.getDocument().getLength());
        });
    }
    
    public void connectionClosed() {
        SwingUtilities.invokeLater(() -> {
            btnConnect.setEnabled(true);
            txtUsername.setEnabled(true);
            txtServerIP.setEnabled(true);
            txtMessage.setEnabled(false);
            btnSend.setEnabled(false);
            appendMessage("Disconnected from server");
        });
    }
}