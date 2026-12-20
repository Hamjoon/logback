package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogOutputStream_getPort_4_STest {

    @Test
    public void testGetPort() throws Exception {
        // Arrange: choose a non‑standard syslog port to avoid clashes with any real syslog daemon
        final int expectedPort = 12345;
        SyslogOutputStream syslogOutputStream = new SyslogOutputStream("localhost", expectedPort);

        try {
            // Act: retrieve the port via the getter
            int actualPort = syslogOutputStream.getPort();

            // Assert: the getter must return the same value supplied to the constructor
            assertEquals("SyslogOutputStream#getPort() should return the port passed to the constructor",
                         expectedPort, actualPort);
        } finally {
            // Clean‑up: close the stream to release any underlying socket resources
            syslogOutputStream.close();
        }
    }
}
