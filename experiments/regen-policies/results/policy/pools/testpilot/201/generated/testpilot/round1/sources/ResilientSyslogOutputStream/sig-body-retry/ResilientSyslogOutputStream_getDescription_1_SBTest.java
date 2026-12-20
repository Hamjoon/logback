package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientSyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResilientSyslogOutputStream_getDescription_1_SBTest {

    @Test
    public void testGetDescription() throws Exception {
        // Arrange: use a host that is guaranteed to resolve on any machine.
        // "localhost" always resolves to the loop‑back address, avoiding
        // UnknownHostException that occurs with a non‑existent domain.
        String host = "localhost";
        int port = 12345;

        // The constructor may attempt to open a socket; we only need the
        // description, so we create the stream and immediately close it
        // after the assertion to free any resources.
        ResilientSyslogOutputStream stream = new ResilientSyslogOutputStream(host, port);
        try {
            // Act: obtain the description string
            String description = stream.getDescription();

            // Assert: the description must match the expected format
            assertEquals("syslog [" + host + ":" + port + "]", description);
        } finally {
            // Ensure the underlying socket (if any) is closed.
            stream.close();
        }
    }
}
