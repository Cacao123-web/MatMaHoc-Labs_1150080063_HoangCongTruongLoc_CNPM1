package week_04;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.KeyAgreement;
import javax.crypto.interfaces.DHPublicKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/** Các phép toán Diffie-Hellman, dẫn xuất khóa và mã hóa minh họa cho LAB 4. */
public final class CryptoUtil {
    private static final SecureRandom RANDOM = new SecureRandom();

    private CryptoUtil() {
    }

    public static String toHex(byte[] data) {
        StringBuilder result = new StringBuilder(data.length * 2);
        for (byte value : data) {
            result.append(String.format("%02X", value & 0xFF));
        }
        return result.toString();
    }

    public static byte[] fromHex(String hex) {
        String value = hex.trim();
        if (value.isEmpty() || value.length() % 2 != 0 || !value.matches("[0-9A-Fa-f]+")) {
            throw new IllegalArgumentException("Chuỗi HEX không hợp lệ.");
        }
        byte[] result = new byte[value.length() / 2];
        for (int i = 0; i < result.length; i++) {
            result[i] = (byte) Integer.parseInt(value.substring(i * 2, i * 2 + 2), 16);
        }
        return result;
    }

    public static String toBase64(byte[] data) {
        return Base64.getEncoder().encodeToString(data);
    }

    public static byte[] fromBase64(String value) {
        try {
            return Base64.getDecoder().decode(value.trim());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Dữ liệu Base64 không hợp lệ.", ex);
        }
    }

    public static KeyPair generateDhKeyPair() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("DH");
        generator.initialize(2048, RANDOM);
        return generator.generateKeyPair();
    }

    public static KeyPair generateDhKeyPair(PublicKey peer) throws Exception {
        if (!(peer instanceof DHPublicKey dhPeer)) {
            throw new IllegalArgumentException("Khóa công khai không phải khóa Diffie-Hellman.");
        }
        KeyPairGenerator generator = KeyPairGenerator.getInstance("DH");
        generator.initialize(dhPeer.getParams(), RANDOM);
        return generator.generateKeyPair();
    }

    public static PublicKey importPublicKey(byte[] encoded) throws Exception {
        return KeyFactory.getInstance("DH").generatePublic(new X509EncodedKeySpec(encoded));
    }

    public static byte[] sharedSecret(PrivateKey mine, PublicKey peer) throws Exception {
        KeyAgreement agreement = KeyAgreement.getInstance("DH");
        agreement.init(mine);
        agreement.doPhase(peer, true);
        return agreement.generateSecret();
    }

    public static String fingerprint(byte[] secret) throws Exception {
        return toHex(MessageDigest.getInstance("SHA-256").digest(secret)).substring(0, 16);
    }

    public static byte[] deriveDesKey(byte[] secret) throws Exception {
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        sha.update("LAB4-DES".getBytes(StandardCharsets.US_ASCII));
        return Arrays.copyOf(sha.digest(secret), 8);
    }

    public static byte[] deriveAesKey(byte[] secret) throws Exception {
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        sha.update("LAB4-AES".getBytes(StandardCharsets.US_ASCII));
        return Arrays.copyOf(sha.digest(secret), 16);
    }

    public static String encryptDes(String text, String keyHex) throws Exception {
        byte[] iv = new byte[8];
        RANDOM.nextBytes(iv);
        Cipher cipher = Cipher.getInstance("DES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, desKey(keyHex), new IvParameterSpec(iv));
        byte[] ciphertext = cipher.doFinal(text.getBytes(StandardCharsets.UTF_8));
        byte[] result = new byte[iv.length + ciphertext.length];
        System.arraycopy(iv, 0, result, 0, iv.length);
        System.arraycopy(ciphertext, 0, result, iv.length, ciphertext.length);
        return toBase64(result);
    }

    public static String decryptDes(String encoded, String keyHex) throws Exception {
        byte[] input = fromBase64(encoded);
        if (input.length < 16 || (input.length - 8) % 8 != 0) {
            throw new IllegalArgumentException("Bản mã DES không hợp lệ hoặc quá ngắn.");
        }
        Cipher cipher = Cipher.getInstance("DES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, desKey(keyHex),
                new IvParameterSpec(Arrays.copyOf(input, 8)));
        return new String(cipher.doFinal(input, 8, input.length - 8), StandardCharsets.UTF_8);
    }

    private static SecretKeySpec desKey(String keyHex) {
        byte[] key = fromHex(keyHex);
        if (key.length != 8) {
            throw new IllegalArgumentException("Khóa DES phải gồm 8 byte (16 ký tự HEX).");
        }
        return new SecretKeySpec(key, "DES");
    }

    public static String encryptAesGcm(String plain, byte[] aesKey) throws Exception {
        requireAesKey(aesKey);
        byte[] iv = new byte[12];
        RANDOM.nextBytes(iv);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(aesKey, "AES"),
                new GCMParameterSpec(128, iv));
        byte[] ciphertext = cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8));
        byte[] result = new byte[iv.length + ciphertext.length];
        System.arraycopy(iv, 0, result, 0, iv.length);
        System.arraycopy(ciphertext, 0, result, iv.length, ciphertext.length);
        return toBase64(result);
    }

    public static String decryptAesGcm(String encoded, byte[] aesKey) throws Exception {
        requireAesKey(aesKey);
        byte[] input = fromBase64(encoded);
        if (input.length < 28) {
            throw new IllegalArgumentException("Bản mã AES-GCM không hợp lệ.");
        }
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(aesKey, "AES"),
                new GCMParameterSpec(128, input, 0, 12));
        return new String(cipher.doFinal(input, 12, input.length - 12), StandardCharsets.UTF_8);
    }

    private static void requireAesKey(byte[] key) {
        if (key == null || key.length != 16) {
            throw new IllegalArgumentException("Khóa AES phải có độ dài 16 byte.");
        }
    }
}
