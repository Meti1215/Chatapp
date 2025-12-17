import java.io.*;
import java.net.*;

public class ChatClient {

    private PrintWriter out;
    private BufferedReader in;

    public ChatClient(String user, String pass) {
        try {
            Socket socket = new Socket("localhost", 7070);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            out.println(user);
            out.println(pass);

        } catch (Exception e) {
            System.out.println("Connection failed");
        }
    }

    public void send(String msg) {
        out.println(msg);
    }

    public void disconnect() {
        out.println("/disconnect");
    }

    public BufferedReader reader() {
        return in;
    }
}
