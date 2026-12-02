package ch.ethz.seb.sps.server.servicelayer.impl;

import ch.ethz.seb.sps.server.servicelayer.SessionCipher;
import ch.ethz.seb.sps.server.servicelayer.SessionCipherService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import javax.crypto.CipherInputStream;
import java.io.InputStream;

@Service
@Lazy
public class SessionCipherServiceImpl implements SessionCipherService {

    private static final Logger log = LoggerFactory.getLogger(SessionCipherServiceImpl.class);

    private final ProctoringCacheService proctoringCacheService;

    public SessionCipherServiceImpl(
            final ProctoringCacheService proctoringCacheService) {

        this.proctoringCacheService = proctoringCacheService;
    }

    @Override
    public InputStream getEncryptionStream(final InputStream in, final String sessionUUID) {
        try {

            final SessionCipher sessionCipher = proctoringCacheService.getSessionCipher(sessionUUID);
            if (sessionCipher == null) {
                return in;
            }

            return new CipherInputStream(in, sessionCipher.getForEncryption());

        } catch (Exception e) {
            log.error("Failed to get encryption cipher for session: {} cause: {}", sessionUUID, e.getMessage());
            return in;
        }
    }

    @Override
    public InputStream getDecryptionStream(final InputStream in, final String sessionUUID) {
        try {

            final SessionCipher sessionCipher = proctoringCacheService.getSessionCipher(sessionUUID);
            if (sessionCipher == null) {
                return in;
            }

            return new CipherInputStream(in, sessionCipher.getForDecryption());

        } catch (Exception e) {
            log.error("Failed to get decryption cipher for session: {} cause: {}", sessionUUID, e.getMessage());
            return in;
        }
    }
}
