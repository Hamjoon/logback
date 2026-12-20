package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientSyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link ResilientSyslogOutputStream#toString()} implementation.
 * The exact format of the string is not part of the public contract, but it
 * must contain the remote host and port supplied at construction time.
 */
public class ResilientSyslogOutputStream_toString_3_STest {

    @Test
    public void testToString() throws Exception {
        // Arrange: create a ResilientSyslogOutputStream with known host/port.
        final String host = "example.com";
        final int port = 12345;
        ResilientSyslogOutputStream resilientStream = new ResilientSyslogOutputStream(host, port);
        try {
            // Act: obtain the string representation.
            String description = resilientStream.toString();

            // Assert: the description must contain both the host and the port.
            assertThat("toString() should contain the configured host",
                    description, Matchers.containsString(host));
            assertThat("toString() should contain the configured port",
                    description, Matchers.containsString(String.valueOf(port)));
        } finally {
            // Clean‑up: close the stream to release any underlying resources.
            resilientStream.close();
        }
    }
}
