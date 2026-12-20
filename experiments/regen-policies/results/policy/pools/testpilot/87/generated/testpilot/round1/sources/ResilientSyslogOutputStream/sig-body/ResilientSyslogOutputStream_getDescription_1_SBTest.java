package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientSyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResilientSyslogOutputStream_getDescription_1_SBTest {

    @Test
    public void testGetDescription() throws Exception {
        // Arrange: create a ResilientSyslogOutputStream with known host and port.
        String host = "localhost";
        int port = 514;
        ResilientSyslogOutputStream stream = new ResilientSyslogOutputStream(host, port);

        // Act: obtain the description.
        String description = stream.getDescription();

        // Assert: the description must match the expected format.
        assertEquals("syslog [localhost:514]", description);
    }
}
