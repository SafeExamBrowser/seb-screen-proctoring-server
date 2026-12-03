package ch.ethz.seb.sps.server.servicelayer;

public class SessionEncryptionException extends RuntimeException {
    public SessionEncryptionException(String message) {
        super(message);
    }

    public SessionEncryptionException(String message, Throwable cause) {
        super(message, cause);
    }
}
