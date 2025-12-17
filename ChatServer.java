import java.io.*;
import java.net.*;
import java.time.*;
import java.util.*;

public class ChatServer {

    static class User {
        String password;
        PrintWriter out;
        boolean online;
        String lastSeen;

        User(String password, PrintWriter out) {
            this.password = password;
            this.out = out;
            this.online = true;
            this.lastSeen = "Online";
        }
    }

    private static Map<String, User> users = new HashMap<>();

    public static void main(String[] args) {
        System.out.println(" The Server started on port 7070");

        try (ServerSocket server = new ServerSocket(7070)) {
            while (true) {
                Socket socket = server.accept();
                new Thread(() -> handleClient(socket)).start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void handleClient(Socket socket) {
        String username = "";
        try {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            username = in.readLine();
            String password = in.readLine();

            users.put(username, new User(password, out));
            broadcast( username + " is online");

            String msg;
            while ((msg = in.readLine()) != null) {
                if (msg.equals("/disconnect")) {
                    break;
                }
                broadcast(username + ": " + msg);
            }

        } catch (Exception e) {
            System.out.println("User disconnected");
        } finally {
            if (users.containsKey(username)) {
                User u = users.get(username);
                u.online = false;
                u.lastSeen = LocalTime.now().toString().substring(0,5);
                broadcast(username + " last seen at " + u.lastSeen);
            }
        }
    }

    private static void broadcast(String msg) {
        for (User u : users.values()) {
            if (u.online) {
                u.out.println(msg);
            }
        }
    }
}
