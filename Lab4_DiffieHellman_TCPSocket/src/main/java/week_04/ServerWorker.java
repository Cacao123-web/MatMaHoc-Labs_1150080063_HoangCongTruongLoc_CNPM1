package week_04;

import java.io.EOFException;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.function.Consumer;

/** Server socket chạy nền để không chặn Swing Event Dispatch Thread. */
public final class ServerWorker {
    private final int port;
    private final Consumer<String> log;
    private volatile boolean running;
    private volatile ServerSocket serverSocket;
    private volatile Socket activeSocket;

    public ServerWorker(int port, Consumer<String> log) {
        this.port = port;
        this.log = log;
    }

    public synchronized void start() throws IOException {
        if (running) {
            throw new IllegalStateException("Server đang chạy.");
        }
        serverSocket = new ServerSocket(port);
        running = true;
        Thread thread = new Thread(this::loop, "server-" + port);
        thread.setDaemon(true);
        thread.start();
        log.accept("Server đang nghe cổng " + port + ". Chờ client...");
    }

    public synchronized void stop() {
        running = false;
        closeSocket(activeSocket);
        closeServerSocket(serverSocket);
    }

    public boolean isRunning() {
        return running;
    }

    private void loop() {
        while (running) {
            try (Socket socket = serverSocket.accept()) {
                activeSocket = socket;
                try (SocketProtocol.Channel channel = SocketProtocol.server(socket)) {
                    log.accept("Client kết nối: " + socket.getRemoteSocketAddress()
                            + " | vân tay khóa AES = " + channel.keyFingerprint());
                    HistoryDao.tryInsert("Server", "ACCEPT", "SUCCESS");
                    while (running) {
                        String plain = channel.receive();
                        log.accept("Ciphertext: " + channel.lastCiphertext());
                        log.accept("Plaintext : " + plain);
                        HistoryDao.tryInsert("Server", "RECEIVE", "SUCCESS");
                    }
                } catch (EOFException ex) {
                    log.accept("Client đã ngắt kết nối.");
                    HistoryDao.tryInsert("Server", "CLIENT_DISCONNECT", "SUCCESS");
                } catch (Exception ex) {
                    if (running) {
                        log.accept("Lỗi kết nối: " + ex.getMessage());
                        HistoryDao.tryInsert("Server", "RECEIVE", "FAIL");
                    }
                } finally {
                    activeSocket = null;
                }
            } catch (IOException ex) {
                if (running) {
                    log.accept("Lỗi server: " + ex.getMessage());
                }
            }
        }
        log.accept("Server đã dừng.");
    }

    private static void closeSocket(Socket socket) {
        if (socket != null) {
            try {
                socket.close();
            } catch (IOException ex) {
                throw new IllegalStateException("Không đóng được socket client.", ex);
            }
        }
    }

    private static void closeServerSocket(ServerSocket socket) {
        if (socket != null) {
            try {
                socket.close();
            } catch (IOException ex) {
                throw new IllegalStateException("Không đóng được server socket.", ex);
            }
        }
    }
}
