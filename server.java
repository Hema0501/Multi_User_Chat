import java.io.*;
import java.net.*;
import java.sql.*;
import java.util.*;

public class server {
    private static final int PORT = 1234;
    private static Set<ClientHandler> clientHandlers = new HashSet<>();

    // Database credentials
    private static final String DB_URL = "jdbc:mysql://localhost:3306/chatdb";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "12345";


    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("✅ Server started on port " + PORT);

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("👤 New client connected");

                ClientHandler handler = new ClientHandler(socket);
                clientHandlers.add(handler);
                new Thread(handler).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    static void broadcast(String message, ClientHandler excludeUser) {
        for (ClientHandler aUser : clientHandlers) {
            if (aUser != excludeUser) {
                aUser.sendMessage(message);
            }
        }
    }

    static void saveMessageToDB(String username, String message) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            String query = "INSERT INTO messages (username, message) VALUES (?, ?)";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, username);
            ps.setString(2, message);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    static class ClientHandler implements Runnable {
        private Socket socket;
        private PrintWriter writer;
        private String username;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                InputStream input = socket.getInputStream();
                BufferedReader reader = new BufferedReader(new InputStreamReader(input));

                OutputStream output = socket.getOutputStream();
                writer = new PrintWriter(output, true);

                username = reader.readLine();
                System.out.println(username + " joined the chat.");
                broadcast("🟢 " + username + " joined the chat.", this);

                String clientMessage;

                while ((clientMessage = reader.readLine()) != null) {
                    String messageToSend = username + ": " + clientMessage;
                    System.out.println(messageToSend);
                    broadcast(messageToSend, this);
                    saveMessageToDB(username, clientMessage);
                }

            } catch (IOException ex) {
                System.out.println(username + " disconnected.");
            } finally {
                try {
                    socket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                clientHandlers.remove(this);
                broadcast("🔴 " + username + " left the chat.", this);
            }
        }

        void sendMessage(String message) {
            writer.println(message);
        }
    }
}
