import java.io.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class Accounts {
    static final String ADMIN = "admin@blooddonation.com";
    static final String ADMIN_PASSWORD = "Admin@123";
    static final String DEMO_USER = "demo@example.test";
    static final String DEMO_PASSWORD = "Demo@123";
    private final Properties records = new Properties();
    private final Path file;

    public Accounts(Path directory) throws IOException {
        Files.createDirectories(directory);
        file = directory.resolve("accounts.properties");
        if (Files.exists(file)) {
            try (InputStream in = Files.newInputStream(file)) { records.load(in); }
        }
        if (!records.containsKey(ADMIN + ".hash")) {
            register(ADMIN, "Administrator", ADMIN_PASSWORD.toCharArray());
        }
    }

    public static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public static boolean validEmail(String email) {
        return email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+");
    }

    private static byte[] hash(char[] password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, 120000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing is unavailable.", e);
        } finally {
            spec.clearPassword();
        }
    }

    public void register(String email, String name, char[] password) throws IOException {
        email = normalize(email);
        if (!validEmail(email) || name.trim().isEmpty() || password.length < 6)
            throw new IllegalArgumentException("Enter a name, valid email and password (at least 6 characters).");
        if (records.containsKey(email + ".hash"))
            throw new IllegalArgumentException("Email already registered.");
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        records.setProperty(email + ".name", name.trim());
        records.setProperty(email + ".salt", Base64.getEncoder().encodeToString(salt));
        records.setProperty(email + ".hash", Base64.getEncoder().encodeToString(hash(password, salt)));
        try (OutputStream out = Files.newOutputStream(file)) { records.store(out, "Demo login accounts"); }
    }

    public boolean login(String email, char[] password) {
        email = normalize(email);
        String saved = records.getProperty(email + ".hash");
        if (saved == null) return false;
        byte[] salt = Base64.getDecoder().decode(records.getProperty(email + ".salt"));
        return MessageDigest.isEqual(Base64.getDecoder().decode(saved), hash(password, salt));
    }

    public boolean exists(String email) { return records.containsKey(normalize(email)+".hash"); }
    public String name(String email) { return records.getProperty(normalize(email) + ".name", email); }
    public boolean isAdmin(String email) { return ADMIN.equals(normalize(email)); }
}
