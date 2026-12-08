package week_04;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.PublicKey;

/** Bắt tay Diffie-Hellman và trao đổi thông điệp được xác thực bằng AES-GCM. */
public final class SocketProtocol {
    public static final int DEFAULT_PORT = 12345;
    private static final int MAX_MESSAGE_BYTES = 16_000;

    private SocketProtocol() {
    }

    public static final class Channel implements AutoCloseable {
        private final Socket socket;
        private final DataInputStream input;
        private final DataOutputStream output;
        private final byte[] key;
        private String lastCiphertext;

        private Channel(Socket socket, DataInputStream input, DataOutputStream output,
                byte[] key) {
            this.socket = socket;
            this.input = input;
            this.output = output;
            this.key = key;
        }

        public synchronized String send(String message) throws Exception {
            if (message.getBytes(StandardCharsets.UTF_8).length > MAX_MESSAGE_BYTES) {
                throw new IllegalArgumentException("Thông điệp quá dài (> 16 000 byte UTF-8).");
            }
            String ciphertext = CryptoUtil.encryptAesGcm(message, key);
            output.writeUTF(ciphertext);
            output.flush();
            return ciphertext;
        }

        public String receive() throws Exception {
            lastCiphertext = input.readUTF();
            return CryptoUtil.decryptAesGcm(lastCiphertext, key);
        }

        public String lastCiphertext() {
            return lastCiphertext;
        }

        public String keyFingerprint() throws Exception {
            return CryptoUtil.fingerprint(key);
        }

        @Override
        public void close() throws java.io.IOException {
            socket.close();
            java.util.Arrays.fill(key, (byte) 0);
        }
    }

    public static Channel server(Socket socket) throws Exception {
        DataInputStream input = new DataInputStream(socket.getInputStream());
        DataOutputStream output = new DataOutputStream(socket.getOutputStream());
        socket.setSoTimeout(15_000);
        KeyPair keys = CryptoUtil.generateDhKeyPair();
        output.writeUTF(CryptoUtil.toBase64(keys.getPublic().getEncoded()));
        output.flush();
        PublicKey clientPublic = CryptoUtil.importPublicKey(
                CryptoUtil.fromBase64(input.readUTF()));
        byte[] secret = CryptoUtil.sharedSecret(keys.getPrivate(), clientPublic);
        socket.setSoTimeout(0);
        byte[] key = CryptoUtil.deriveAesKey(secret);
        java.util.Arrays.fill(secret, (byte) 0);
        return new Channel(socket, input, output, key);
    }

    public static Channel client(Socket socket) throws Exception {
        DataInputStream input = new DataInputStream(socket.getInputStream());
        DataOutputStream output = new DataOutputStream(socket.getOutputStream());
        socket.setSoTimeout(15_000);
        PublicKey serverPublic = CryptoUtil.importPublicKey(
                CryptoUtil.fromBase64(input.readUTF()));
        KeyPair keys = CryptoUtil.generateDhKeyPair(serverPublic);
        output.writeUTF(CryptoUtil.toBase64(keys.getPublic().getEncoded()));
        output.flush();
        byte[] secret = CryptoUtil.sharedSecret(keys.getPrivate(), serverPublic);
        socket.setSoTimeout(0);
        byte[] key = CryptoUtil.deriveAesKey(secret);
        java.util.Arrays.fill(secret, (byte) 0);
        return new Channel(socket, input, output, key);
    }
}
