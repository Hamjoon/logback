package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ResilientSyslogOutputStream#getDescription()}.
 */
public class ResilientSyslogOutputStream_getDescription_1_STest {

    @Test
    public void testGetDescription() {
        // Arrange: create a ResilientSyslogOutputStream with known host and port.
        String host = "localhost";
        int port = 514;
        ResilientSyslogOutputStream resilient = new ResilientSyslogOutputStream(host, port);

        // Act: obtain its description.
        String description = resilient.getDescription();

        // Assert: the description should be formatted as
        // "ResilientSyslogOutputStream(host:port)".
        String expected = "ResilientSyslogOutputStream(" + host + ":" + port + ")";
        assertEquals("Description should combine class name and host:port",
                     expected, description);
    }
}
