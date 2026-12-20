package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientSyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link ResilientSyslogOutputStream#toString()} implementation.
 * The {@code toString()} method is expected to contain the host and port
 * supplied at construction time, which makes debugging easier.
 */
public class ResilientSyslogOutputStream_toString_3_STest {

    @Test
    public void testToString() {
        // Arrange: create a ResilientSyslogOutputStream with known parameters.
        String host = "test-host.example.com";
        int port = 12345;
        int reconnectionDelay = 2000; // milliseconds – value is not relevant for the test
        ResilientSyslogOutputStream resilientStream =
                new ResilientSyslogOutputStream(host, port, reconnectionDelay);

        // Act: obtain the string representation.
        String description = resilientStream.toString();

        // Assert: the description must contain the class name, host and port.
        assertThat("toString() should contain the class name",
                description, Matchers.containsString(ResilientSyslogOutputStream.class.getSimpleName()));
        assertThat("toString() should contain the configured host",
                description, Matchers.containsString(host));
        assertThat("toString() should contain the configured port",
                description, Matchers.containsString(String.valueOf(port)));
    }
}
