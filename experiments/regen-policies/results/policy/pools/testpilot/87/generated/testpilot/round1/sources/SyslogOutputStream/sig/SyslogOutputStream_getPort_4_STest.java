package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogOutputStream_getPort_4_STest {

    @Test
    public void testGetPort() throws Exception {
        // Arrange: choose a port number that is unlikely to be privileged
        int expectedPort = 1514;
        // SyslogOutputStream may throw UnknownHostException, so we propagate any exception
        SyslogOutputStream sos = new SyslogOutputStream("localhost", expectedPort);

        // Act: retrieve the port via the getter
        int actualPort = sos.getPort();

        // Assert: the getter must return the same value supplied to the constructor
        assertEquals("The port returned by getPort() should match the constructor argument",
                     expectedPort, actualPort);
    }
}
