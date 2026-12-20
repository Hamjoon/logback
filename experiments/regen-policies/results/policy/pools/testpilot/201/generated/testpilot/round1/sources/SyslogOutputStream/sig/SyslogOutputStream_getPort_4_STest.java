package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogOutputStream_getPort_4_STest {

    @Test
    public void testGetPort() throws Exception {
        // Arrange: create a SyslogOutputStream with a known port number.
        final int expectedPort = 12345;
        SyslogOutputStream syslogOutputStream = new SyslogOutputStream("localhost", expectedPort);

        try {
            // Act: retrieve the port via the getter.
            int actualPort = syslogOutputStream.getPort();

            // Assert: the returned port must match the one supplied to the constructor.
            assertEquals("SyslogOutputStream#getPort() should return the port supplied at construction",
                         expectedPort, actualPort);
        } finally {
            // Clean‑up: close the stream to release any underlying resources.
            syslogOutputStream.close();
        }
    }
}
