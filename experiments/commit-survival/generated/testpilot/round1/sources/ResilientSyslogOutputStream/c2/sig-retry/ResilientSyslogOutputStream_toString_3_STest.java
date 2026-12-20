package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientSyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link ResilientSyslogOutputStream#toString()} implementation.
 * The current {@code toString()} implementation returns the default
 * {@code Object#toString()} value (i.e. the fully‑qualified class name
 * followed by the identity hash code).  This test verifies that the
 * returned string is non‑null and follows that expected pattern.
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

            // Assert: the description must be non‑null and contain the class name
            // followed by an '@' sign (the default Object#toString format).
            assertNotNull("toString() should not return null", description);
            assertThat("toString() should contain the fully‑qualified class name",
                    description, Matchers.containsString(ResilientSyslogOutputStream.class.getName()));
            assertThat("toString() should contain the '@' separator used by Object#toString()",
                    description, Matchers.containsString("@"));
        } finally {
            // Clean‑up: close the stream to release any underlying resources.
            resilientStream.close();
        }
    }
}
