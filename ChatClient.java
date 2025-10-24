import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;

public class ChatClient {
    private String hostname = "localhost";
    private int port = 1234;
    private String username;

    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;

    private JFrame frame;
    private JTextArea textArea;
    private JTextField textField;
    private JButton sendButton;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ChatClient::new);
    }

    public ChatClient() {
        showLoginUI();
    }

    private void showLoginUI() {
        String name = JOptionPane.showInputDialog(null, "Enter your name:", "Login", JOptionPane.PLAIN_MESSAGE);
        if (name == null || name.trim().isEmpty()) {
            System.exit(0);
        }
        username = name.trim();
        connect();
        createChatUI();
        new Thread(this::listenForMessages).start();
    }

    private void connect() {
        try {
            socket = new Socket(hostname, port);
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            writer = new PrintWriter(socket.getOutputStream(), true);

            writer.println(username);
            System.out.println("Connected to chat server.");

        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "❌ Unable to connect to server. Make sure the server is running!", "Connection Error", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        }
    }

    private void createChatUI() {
        frame = new JFrame("Chat - " + username);
        textArea = new JTextArea(20, 40);
        textArea.setEditable(false);

        textField = new JTextField(30);
        sendButton = new JButton("Send");

        sendButton.addActionListener(e -> sendMessage());
        textField.addActionListener(e -> sendMessage());

        JPanel panel = new JPanel();
        panel.add(textField);
        panel.add(sendButton);

        frame.getContentPane().add(new JScrollPane(textArea), BorderLayout.CENTER);
        frame.getContentPane().add(panel, BorderLayout.SOUTH);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    private void sendMessage() {
        String message = textField.getText().trim();
        if (!message.isEmpty()) {
            writer.println(message);
            textField.setText("");
        }
    }

    private void listenForMessages() {
        try {
            String message;
            while ((message = reader.readLine()) != null) {
                textArea.append(message + "\n");
            }
        } catch (IOException e) {
            textArea.append("Connection lost.\n");
        }
    }
}
