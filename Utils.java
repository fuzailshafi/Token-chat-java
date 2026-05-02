import java.io.*;
import java.time.LocalDateTime;

public class Utils {

    public static String encrypt(String msg) {
        StringBuilder sb = new StringBuilder();
        for (char c : msg.toCharArray()) {
            sb.append((char)(c + 1));
        }
        return sb.toString();
    }

    public static String decrypt(String msg) {
        StringBuilder sb = new StringBuilder();
        for (char c : msg.toCharArray()) {
            sb.append((char)(c - 1));
        }
        return sb.toString();
    }

    public static String createSegment(int src, int dst, int seq, int ack, String flag, String data) {
        return "SRC:" + src + "|DST:" + dst + "|SEQ:" + seq +
               "|ACK:" + ack + "|FLAG:" + flag + "|DATA:" + data;
    }

    public static void log(String filename, String segment) {
        try {
            FileWriter fw = new FileWriter(filename, true);
            fw.write(LocalDateTime.now() + " -> " + segment + "\n");
            fw.close();
        } catch (IOException e) {
            System.out.println("Logging error");
        }
    }

    public static String getField(String segment, String key) {
        if (segment == null) return "";

        for (String part : segment.split("\\|")) {
            if (part.startsWith(key + ":")) {
                return part.split(":", 2)[1];
            }
        }
        return "";
    }
}