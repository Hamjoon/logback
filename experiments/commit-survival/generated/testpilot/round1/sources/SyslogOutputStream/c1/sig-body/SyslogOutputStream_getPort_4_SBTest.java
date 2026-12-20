package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogOutputStream_getPort_4_SBTest {

    @Test
    public void testGetPort() throws Exception {
        // Arrange: choose a deterministic port number and a reachable host.
        final int expectedPort = 514;               // standard syslog port
        final String host = "localhost";

        // Act: create the SyslogOutputStream and query its port.
        SyslogOutputStream syslogOutputStream = new SyslogOutputStream(host, expectedPort);
        int actualPort = syslogOutputStream.getPort();

        // Assert: the returned port must match the one supplied to the constructor.
        assertEquals("SyslogOutputStream#getPort() should return the port supplied at construction",
                     expectedPort, actualPort);

        // Clean‑up: close the underlying socket to avoid resource leaks.
        syslogOutputStream.close();
    }
}
