package week_04;

import java.net.Socket;
import java.util.Scanner;

/** Client dòng lệnh; gõ exit để ngắt kết nối. */
public class socket_Client {
    public static void main(String[] args) throws Exception {
        String host = args.length > 0 ? args[0] : "127.0.0.1";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : SocketProtocol.DEFAULT_PORT;
        try (Socket socket = new Socket(host, port);
                SocketProtocol.Channel channel = SocketProtocol.client(socket);
                Scanner scanner = new Scanner(System.in, "UTF-8")) {
            System.out.println("CLIENT: da ket noi " + host + ":" + port
                    + " | khoa AES (van tay) = " + channel.keyFingerprint());
            while (true) {
                System.out.print("Nhap thong diep (exit de thoat): ");
                if (!scanner.hasNextLine()) {
                    break;
                }
                String text = scanner.nextLine();
                if (text.equalsIgnoreCase("exit")) {
                    break;
                }
                System.out.println(" Da gui ciphertext: " + channel.send(text));
            }
        }
        System.out.println("CLIENT: da ngat ket noi.");
    }
}
