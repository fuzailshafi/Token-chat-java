import java.io.*;
import java.net.*;

public class ClientA {
    public static void main(String[] args) throws Exception {

        Socket socket = new Socket("localhost", 5003);

        BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader userInput = new BufferedReader(
                new InputStreamReader(System.in));

        int seq = 0;
        boolean hasToken = true; // A starts

        while (true) {

            while (hasToken) {

                System.out.println("You have TOKEN");
                System.out.print("Enter message OR PASS: ");
                String input = userInput.readLine();

                if (input.equalsIgnoreCase("PASS")) {
                    out.println(Utils.createSegment(6000, 5003, seq, seq, "TOKEN", "PASS"));
                    hasToken = false;
                    break;
                }

                if (input.equalsIgnoreCase("exit")) {
                    out.println(Utils.createSegment(6000, 5003, seq, seq, "FIN", "CLOSE"));
                    socket.close();
                    return;
                }

                seq++;

                String enc = Utils.encrypt(input);
                out.println(Utils.createSegment(6000, 5003, seq, seq, "DATA", enc));

                String ack = in.readLine();

                if (ack == null) {
                    System.out.println("Connection lost.");
                    return;
                }

                Utils.log("logA.txt", ack);
                System.out.println("[ACK RECEIVED]");
            }

            String segment = in.readLine();

            if (segment == null) {
                System.out.println("Server closed connection.");
                break;
            }

            Utils.log("logA.txt", segment);

            String flag = Utils.getField(segment, "FLAG");

            if (flag.equals("DATA")) {
                String msg = Utils.decrypt(Utils.getField(segment, "DATA"));
                System.out.println("Received: " + msg);

                out.println(Utils.createSegment(6000, 5003, seq, seq, "ACK", "OK"));
            }

            else if (flag.equals("TOKEN")) {
                System.out.println("[TOKEN RECEIVED]");
                hasToken = true;
            }

            else if (flag.equals("FIN")) {
                System.out.println("Server closed connection.");
                socket.close();
                break;
            }
        }

        socket.close();
    }
}