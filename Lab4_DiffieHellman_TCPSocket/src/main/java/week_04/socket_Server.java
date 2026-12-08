package week_04;

import java.net.ServerSocket;
import java.net.Socket;

/** Server dòng lệnh của bài 4.2. */
public class socket_Server {
    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : SocketProtocol.DEFAULT_PORT;
        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("SERVER: dang nghe cong TCP " + port + " ...");
            while (true) {
                try (Socket socket = server.accept();
                        SocketProtocol.Channel channel = SocketProtocol.server(socket)) {
                    System.out.println("Client ket noi tu " + socket.getRemoteSocketAddress()
                            + " | khoa AES (van tay) = " + channel.keyFingerprint());
                    while (true) {
                        String plain = channel.receive();
                        System.out.println(" Ciphertext nhan duoc: " + channel.lastCiphertext());
                        System.out.println(" Plaintext giai ma : " + plain);
                    }
                } catch (java.io.EOFException ex) {
                    System.out.println("Client da ngat ket noi. Cho client moi...");
                } catch (Exception ex) {
                    System.out.println("Loi ket noi: " + ex.getMessage());
                }
            }
        }
    }
}
