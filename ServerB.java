import java.io.*;
import java.net.*;

public class ServerB {
    public static void main(String[] args) throws Exception {

        ServerSocket server = new ServerSocket(5003);
        System.out.println("Server waiting...");
        Socket socket = server.accept();

        BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader userInput = new BufferedReader(
                new InputStreamReader(System.in));

        int seq = 0;
        boolean hasToken = false;

        while (true) {

            String segment = in.readLine();

            if (segment == null) {
                System.out.println("Connection closed by client.");
                break;
            }

            Utils.log("logB.txt", segment);

            String flag = Utils.getField(segment, "FLAG");

            if (flag.equals("DATA")) {
                String msg = Utils.decrypt(Utils.getField(segment, "DATA"));
                System.out.println("Received: " + msg);

                // send ACK
                out.println(Utils.createSegment(5003, 6000, seq, seq, "ACK", "OK"));
            }

            else if (flag.equals("TOKEN")) {
                System.out.println("[TOKEN RECEIVED]");
                hasToken = true;
            }

            else if (flag.equals("FIN")) {
                System.out.println("Client closed connection.");
                socket.close();
                break;
            }

            while (hasToken) {

                System.out.println("You have TOKEN");
                System.out.print("Enter message OR PASS: ");
                String input = userInput.readLine();

                if (input.equalsIgnoreCase("PASS")) {
                    out.println(Utils.createSegment(5003, 6000, seq, seq, "TOKEN", "PASS"));
                    hasToken = false;
                    break;
                }

                if (input.equalsIgnoreCase("exit")) {
                    out.println(Utils.createSegment(5003, 6000, seq, seq, "FIN", "CLOSE"));
                    socket.close();
                    server.close();
                    return;
                }

                seq++;

                String enc = Utils.encrypt(input);
                out.println(Utils.createSegment(5003, 6000, seq, seq, "DATA", enc));

                String ack = in.readLine();

                if (ack == null) {
                    System.out.println("Connection lost.");
                    break;
                }

                Utils.log("logB.txt", ack);
                System.out.println("[ACK RECEIVED]");
            }
        }

        server.close();
    }
}