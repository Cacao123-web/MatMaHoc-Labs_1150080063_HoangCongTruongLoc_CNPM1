package week_04;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.util.Arrays;

/** Kiểm thử tự chạy không cần framework bên ngoài. */
public final class CryptoUtilSelfTest {
    private CryptoUtilSelfTest() {
    }

    public static void main(String[] args) throws Exception {
        KeyPair alice = CryptoUtil.generateDhKeyPair();
        KeyPair bob = CryptoUtil.generateDhKeyPair(alice.getPublic());
        byte[] aliceSecret = CryptoUtil.sharedSecret(alice.getPrivate(), bob.getPublic());
        byte[] bobSecret = CryptoUtil.sharedSecret(bob.getPrivate(), alice.getPublic());
        require(Arrays.equals(aliceSecret, bobSecret), "DH secrets must match");
        require(CryptoUtil.fingerprint(aliceSecret).equals(CryptoUtil.fingerprint(bobSecret)),
                "DH fingerprints must match");

        String text = "Xin chào Lab 4 — kiểm thử Unicode";
        String desKey = CryptoUtil.toHex(CryptoUtil.deriveDesKey(aliceSecret));
        String desCiphertext = CryptoUtil.encryptDes(text, desKey);
        require(text.equals(CryptoUtil.decryptDes(desCiphertext, desKey)), "DES round trip");
        expectFailure(() -> CryptoUtil.decryptDes(desCiphertext, "0000000000000000"),
                "wrong DES key must fail padding validation");

        byte[] aesKey = CryptoUtil.deriveAesKey(aliceSecret);
        String aesCiphertext = CryptoUtil.encryptAesGcm(text, aesKey);
        require(text.equals(CryptoUtil.decryptAesGcm(aesCiphertext, aesKey)),
                "AES-GCM round trip");
        byte[] tampered = CryptoUtil.fromBase64(aesCiphertext);
        tampered[tampered.length - 1] ^= 1;
        expectFailure(() -> CryptoUtil.decryptAesGcm(CryptoUtil.toBase64(tampered), aesKey),
                "tampered GCM ciphertext must fail authentication");

        byte[] utf8 = text.getBytes(StandardCharsets.UTF_8);
        require(utf8.length > text.length(), "Unicode sample must exercise UTF-8 byte handling");
        System.out.println("PASS: DH agreement, fingerprints, DES and AES-GCM round trips, "
                + "tamper detection, UTF-8.");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void expectFailure(ThrowingAction action, String message) throws Exception {
        try {
            action.run();
        } catch (Exception expected) {
            return;
        }
        throw new AssertionError(message);
    }

    @FunctionalInterface
    private interface ThrowingAction {
        void run() throws Exception;
    }
}
