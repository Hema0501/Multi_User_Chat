import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;

public class ChatClient extends JFrame {

    private JTextField txtMessage, txtUsername;
    private JTextArea chatArea;
    private JButton btnConnect, btnSend;
    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;
    private boolean connected = false;

    public ChatClient() {
        setTitle("Multi-User Chat Application");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);

        // 🌈 Main panel setup
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(240, 248, 255));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // 🔹 Header panel (username + connect)
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(new Color(0, 102, 204));
        topPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel lblTitle = new JLabel("Multi-User Chat");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));

        txtUsername = new JTextField();
        txtUsername.setBorder(new EmptyBorder(5, 10, 5, 10));
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtUsername.setToolTipText("Enter your username");

        btnConnect = new JButton("Connect");
        btnConnect.setBackground(new Color(255, 255, 255));
        btnConnect.setForeground(new Color(0, 102, 204));
        btnConnect.setFocusPainted(false);
        btnConnect.setFont(new Font("Segoe UI", Font.BOLD, 13));

        topPanel.add(lblTitle, BorderLayout.WEST);
        topPanel.add(txtUsername, BorderLayout.CENTER);
        topPanel.add(btnConnect, BorderLayout.EAST);

        // 💬 Chat area
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        chatArea.setBackground(Color.WHITE);
        chatArea.setForeground(new Color(0, 51, 102));
        chatArea.setBorder(new LineBorder(new Color(200, 200, 200), 1, true));

        JScrollPane scrollPane = new JScrollPane(chatArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Chat Messages"));
        scrollPane.setBackground(Color.WHITE);

        // ✉️ Message input panel
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBorder(new EmptyBorder(10, 0, 0, 0));
        bottomPanel.setBackground(new Color(240, 248, 255));

        txtMessage = new JTextField();
        txtMessage.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtMessage.setBorder(new LineBorder(new Color(180, 180, 180), 1, true));
        txtMessage.setEnabled(false);

        btnSend = new JButton("Send >>");
        btnSend.setBackground(new Color(0, 102, 204));
        btnSend.setForeground(Color.WHITE);
        btnSend.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSend.setEnabled(false);
        btnSend.setFocusPainted(false);
        btnSend.setBorder(new EmptyBorder(8, 16, 8, 16));

        bottomPanel.add(txtMessage, BorderLayout.CENTER);
        bottomPanel.add(btnSend, BorderLayout.EAST);

        // 🧩 Add panels to frame
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        add(mainPanel);

        // ⚙️ Button actions
        btnConnect.addActionListener(e -> connectToServer());
        btnSend.addActionListener(e -> sendMessage());
        txtMessage.addActionListener(e -> sendMessage());
    }

    private void connectToServer() {
        if (connected) return;

        String username = txtUsername.getText().trim();
        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a username first!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            socket = new Socket("localhost", 12341);
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            writer = new PrintWriter(socket.getOutputStream(), true);
            writer.println(username);
            connected = true;

            chatArea.append("Connected as " + username + "\n");
            txtMessage.setEnabled(true);
            btnSend.setEnabled(true);
            txtUsername.setEnabled(false);
            btnConnect.setEnabled(false);

            // Thread to read messages from server
            new Thread(() -> {
                try {
                    String msg;
                    while ((msg = reader.readLine()) != null) {
                        chatArea.append(msg + "\n");
                    }
                } catch (IOException e) {
                    chatArea.append("Disconnected from server.\n");
                }
            }).start();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Cannot connect to server! Make sure the server is running.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void sendMessage() {
        String message = txtMessage.getText().trim();
        if (!message.isEmpty()) {
            writer.println(message);
            txtMessage.setText("");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ChatClient client = new ChatClient();
            client.setVisible(true);
        });
    }
}
