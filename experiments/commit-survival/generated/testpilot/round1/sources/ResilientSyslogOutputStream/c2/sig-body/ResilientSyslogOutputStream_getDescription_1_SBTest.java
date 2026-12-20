package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientSyslogOutputStream;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link ResilientSyslogOutputStream#getDescription()} method.
 */
public class ResilientSyslogOutputStream_getDescription_1_SBTest {

    @Test
    public void testGetDescription() throws Exception {
        // Arrange: create a ResilientSyslogOutputStream with known host and port.
        // The constructor signature in Logback is:
        // ResilientSyslogOutputStream(String syslogHost, int port, int reconnectionDelay, int maxRetries)
        // Using dummy values for reconnectionDelay and maxRetries.
        String host = "example.com";
        int port = 12345;
        ResilientSyslogOutputStream stream =
                new ResilientSyslogOutputStream(host, port, 0, 0);

        // Act: obtain the description.
        String description = stream.getDescription();

        // Assert: the description must match the expected format.
        assertEquals("syslog [" + host + ":" + port + "]", description);
    }
}
