package ch.ethz.seb.sps.server.servicelayer;

import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.spec.KeySpec;
import java.util.Objects;

public class SessionCipher {

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final String KEY_DERIVATION_ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 600_000;   // OWASP recommended minimum for PBKDF2-HMAC-SHA256
    private static final int KEY_LENGTH = 256;       // 256-bit AES key
    private static final int GCM_TAG_LENGTH = 128;
    private static final int SALT_LENGTH = 16;       // 128 bits
    private static final int IV_LENGTH = 12;

    public final String sessionUUID;
    private final SecretKeySpec secretKey;
    private final GCMParameterSpec spec;

    public SessionCipher(
            final String sessionUUID,
            final CharSequence encryptKey) throws Exception {

        this.sessionUUID = sessionUUID;

        final byte[] salt = new byte[SALT_LENGTH];
        final byte[] iv = new byte[IV_LENGTH];
        final byte[] source = sessionUUID.getBytes(StandardCharsets.UTF_8);
        System.arraycopy(source, 0, salt, 0, SALT_LENGTH);
        System.arraycopy(source, 0, iv, 0, IV_LENGTH);

        final SecretKeyFactory factory = SecretKeyFactory.getInstance(KEY_DERIVATION_ALGORITHM);
        final KeySpec spec = new PBEKeySpec(encryptKey.toString().toCharArray(), salt, ITERATIONS, KEY_LENGTH);
        final byte[] keyBytes = factory.generateSecret(spec).getEncoded();
        this.secretKey = new SecretKeySpec(keyBytes, "AES");
        this.spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
    }

    public Cipher getForEncryption() throws Exception {
        final Cipher encryption = Cipher.getInstance(ALGORITHM);
        encryption.init(Cipher.ENCRYPT_MODE, secretKey, spec);
        return encryption;
    }

    public Cipher getForDecryption() throws Exception {
        final Cipher encryption = Cipher.getInstance(ALGORITHM);
        encryption.init(Cipher.DECRYPT_MODE, secretKey, spec);
        return encryption;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        SessionCipher that = (SessionCipher) o;
        return Objects.equals(sessionUUID, that.sessionUUID);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(sessionUUID);
    }
}
