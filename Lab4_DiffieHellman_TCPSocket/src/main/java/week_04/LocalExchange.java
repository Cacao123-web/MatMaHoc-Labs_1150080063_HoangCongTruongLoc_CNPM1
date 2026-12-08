package week_04;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.PublicKey;

/** Trao đổi khóa công khai và khóa DES dẫn xuất qua các tệp dữ liệu cục bộ. */
public final class LocalExchange {
    public static final Path DIR = Path.of("data_lab4");

    private LocalExchange() {
    }

    public static String path(String name) {
        return DIR.resolve(name).toAbsolutePath().toString();
    }

    public static void savePublicKey(String name, PublicKey key) throws Exception {
        Files.createDirectories(DIR);
        Files.writeString(DIR.resolve(name), CryptoUtil.toBase64(key.getEncoded()),
                StandardCharsets.UTF_8);
    }

    public static PublicKey loadPublicKey(String name) throws Exception {
        Path path = DIR.resolve(name);
        if (!Files.isRegularFile(path)) {
            throw new IllegalStateException("Chưa có tệp " + path.toAbsolutePath()
                    + ". Bên kia cần tạo khóa trước.");
        }
        return CryptoUtil.importPublicKey(
                CryptoUtil.fromBase64(Files.readString(path, StandardCharsets.UTF_8)));
    }

    public static void saveText(String name, String text) throws Exception {
        Files.createDirectories(DIR);
        Files.writeString(DIR.resolve(name), text, StandardCharsets.UTF_8);
    }

    public static String loadText(String name) throws Exception {
        Path path = DIR.resolve(name);
        if (!Files.isRegularFile(path)) {
            throw new IllegalStateException("Chưa có tệp " + path.toAbsolutePath()
                    + ". Hãy tạo khóa tương ứng trước.");
        }
        return Files.readString(path, StandardCharsets.UTF_8).trim();
    }
}
