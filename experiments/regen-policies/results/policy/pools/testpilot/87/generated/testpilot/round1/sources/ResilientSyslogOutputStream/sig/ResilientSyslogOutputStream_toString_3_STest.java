package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientSyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link ResilientSyslogOutputStream#toString()} implementation.
 * The {@code toString()} method is expected to contain the remote host and port
 * supplied at construction time.
 */
public class ResilientSyslogOutputStream_toString_3_STest {

    @Test
    public void testToString() throws Exception {
        // Arrange: create a ResilientSyslogOutputStream with known host/port values.
        String host = "my-test-host";
        int port = 12345;
        // The constructor may throw IOException; propagate it as test failure if it occurs.
        ResilientSyslogOutputStream resilientStream = new ResilientSyslogOutputStream(host, port, 0, false);

        // Act: obtain the string representation.
        String description = resilientStream.toString();

        // Assert: the description must contain both the host and the port.
        assertThat("toString() should contain the configured host",
                description, Matchers.containsString(host));
        assertThat("toString() should contain the configured port",
                description, Matchers.containsString(String.valueOf(port)));
    }
}
