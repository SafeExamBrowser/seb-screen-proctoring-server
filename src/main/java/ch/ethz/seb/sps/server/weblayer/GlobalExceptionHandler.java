package ch.ethz.seb.sps.server.weblayer;

import org.apache.catalina.connector.ClientAbortException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.io.IOException;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Common OS-level messages when a client disconnects mid-stream
    private static final List<String> CLIENT_ABORT_MESSAGES = List.of(
            "An established connection was aborted by the software in your host machine",
            "Broken pipe",
            "Connection reset by peer"
    );

    @ExceptionHandler(IOException.class)
    public void handleClientAbortException(IOException ex) throws IOException {
        if (isClientAbort(ex)) {
            // Log a single clean line without the stack trace
            log.debug("Client disconnected prematurely: {}", ex.getMessage());
            return; // Return void so Spring marks it handled and skips writing a response
        }

        // Not a client abort (e.g., disk full, file not found, internal network failure) -> rethrow!
        throw ex;
    }

    private boolean isClientAbort(Throwable ex) {
        // Walk the cause chain in case the IOException is wrapped
        Throwable current = ex;
        while (current != null) {
            String message = current.getMessage();
            if (message != null && CLIENT_ABORT_MESSAGES.stream().anyMatch(message::contains)) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}
