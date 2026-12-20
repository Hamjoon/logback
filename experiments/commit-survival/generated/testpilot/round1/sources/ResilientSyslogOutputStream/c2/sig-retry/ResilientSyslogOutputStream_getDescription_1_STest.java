package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

/**
 * Test for {@link ResilientSyslogOutputStream#getDescription()}.
 */
public class ResilientSyslogOutputStream_getDescription_1_STest {

    @Test
    public void testGetDescription() throws Exception {
        // Create a ResilientSyslogOutputStream with dummy parameters.
        // The constructor of ResilientSyslogOutputStream takes only host and port.
        ResilientSyslogOutputStream resilient =
                new ResilientSyslogOutputStream("dummyHost", 12345);

        // Exercise the method under test.
        String description = resilient.getDescription();

        // Verify that the description follows the format used by the implementation.
        // In Logback the description is built as "Syslog(host:port)".
        assertEquals("Syslog(dummyHost:12345)", description);
    }
}
