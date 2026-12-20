package ch.qos.logback.core.net;

import org.junit.Test;

import java.io.IOException;
import java.net.InetAddress;

import static org.junit.Assert.fail;

/**
 * Tests the {@link SyslogOutputStream#flush()} method.
 * The method is expected to be a no‑op that does not throw an exception
 * while the stream is open, and also does not throw after the stream has been closed.
 */
public class SyslogOutputStream_flush_2_STest {

    @Test
    public void testFlush() throws Exception {
        // Arrange: create a SyslogOutputStream that points to localhost.
        // The constructor expects a host name (String), not an InetAddress.
        String localhost = InetAddress.getByName("127.0.0.1").getHostAddress();
        // Port 514 is the standard syslog port; the socket will be created
        // but no server is required for this test.
        SyslogOutputStream sos = new SyslogOutputStream(localhost, 514);

        // Act: write some data and invoke flush while the stream is open.
        sos.write("test message".getBytes("UTF-8"));
        // The flush method should complete without throwing.
        sos.flush();

        // Clean up: close the stream.
        sos.close();

        // Verify: after closing, flush must still NOT throw an IOException.
        try {
            sos.flush(); // should be a harmless no‑op
        } catch (IOException e) {
            fail("flush() should not throw after the stream has been closed");
        }
    }
}
