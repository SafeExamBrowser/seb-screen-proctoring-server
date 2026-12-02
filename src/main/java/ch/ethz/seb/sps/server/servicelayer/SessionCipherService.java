package ch.ethz.seb.sps.server.servicelayer;

import java.io.InputStream;

public interface SessionCipherService {

    /** Get an encryption input stream from a given screenshot input stream if the session encryption is
     *  enabled for the given session. If not this just returns the given screenshot input stream-
     * @param in screenshot input stream
     * @param sessionUUID Session UUID
     * @return screenshot input stream with applied encryption if enabled for this session */
    InputStream getEncryptionStream(final InputStream in, final String sessionUUID);

    /** Get a decryption input stream from a given screenshot input stream if the session encryption is
     *  enabled for the given session. If not this just returns the given screenshot input stream-
     * @param in screenshot input stream
     * @param sessionUUID Session UUID
     * @return screenshot input stream with applied decryption if enabled for this session */
    InputStream getDecryptionStream(final InputStream in, final String sessionUUID);

}

