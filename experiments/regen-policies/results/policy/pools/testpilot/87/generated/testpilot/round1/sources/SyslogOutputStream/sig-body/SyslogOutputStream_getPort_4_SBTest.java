package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogOutputStream_getPort_4_SBTest {

    @Test
    public void testGetPort() throws Exception {
        // Arrange: choose a deterministic port value
        final int expectedPort = 12345;
        // SyslogOutputStream opens a DatagramSocket; using localhost avoids DNS look‑ups
        SyslogOutputStream syslogOutputStream = new SyslogOutputStream("127.0.0.1", expectedPort);
        try {
            // Act & Assert: the getter must return the port supplied to the constructor
            assertEquals("The port returned by getPort() should match the constructor argument",
                         expectedPort, syslogOutputStream.getPort());
        } finally {
            // Clean up the underlying socket to avoid resource leaks in the test runner
            syslogOutputStream.close();
        }
    }
}
