package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientSyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ResilientSyslogOutputStream#getDescription()}.
 */
public class ResilientSyslogOutputStream_getDescription_1_STest {

    @Test
    public void testGetDescription() throws Exception {
        // Arrange: create a ResilientSyslogOutputStream with known host/port
        String host = "example.com";
        int port = 12345;
        ResilientSyslogOutputStream resilientStream = new ResilientSyslogOutputStream(host, port);

        // Act: obtain the description
        String description = resilientStream.getDescription();

        // Assert: description must be non‑null and contain the expected parts
        assertNotNull("Description should not be null", description);
        assertThat("Description should contain class name, host and port",
                description,
                Matchers.allOf(
                        Matchers.startsWith("ResilientSyslogOutputStream"),
                        Matchers.containsString(host),
                        Matchers.containsString(String.valueOf(port))
                ));
    }
}
