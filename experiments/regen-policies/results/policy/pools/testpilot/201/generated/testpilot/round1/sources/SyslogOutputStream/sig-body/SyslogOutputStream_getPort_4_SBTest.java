package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogOutputStream_getPort_4_SBTest {

    @Test
    public void testGetPort() throws Exception {
        // Arrange: choose a well‑known syslog port
        int expectedPort = 514;
        SyslogOutputStream sos = new SyslogOutputStream("localhost", expectedPort);

        try {
            // Act: retrieve the port via the getter
            int actualPort = sos.getPort();

            // Assert: the returned port must match the one supplied to the constructor
            assertEquals("SyslogOutputStream#getPort() should return the port supplied at construction",
                         expectedPort, actualPort);
        } finally {
            // Clean‑up: close the stream to release any underlying socket resources
            sos.close();
        }
    }
}
