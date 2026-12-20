package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;

/**
 * Tests for {@link SyslogOutputStream#close()}.
 */
public class SyslogOutputStream_close_3_STest {

    @Test
    public void testClose() throws Exception {
        // Create a SyslogOutputStream that uses UDP (no real server needed)
        SyslogOutputStream sos = new SyslogOutputStream(
                "127.0.0.1",   // remote host (loop‑back)
                514,           // syslog port (standard, but UDP socket will be created regardless of server)
                0,             // facility (not used for this test)
                "",            // suffix pattern
                false          // useTcp = false → UDP
        );

        // First close should succeed without throwing
        sos.close();

        // Closing again must be a no‑op and must not throw an exception
        sos.close(); // if an exception is thrown the test will fail automatically

        // After the stream has been closed, any attempt to write must fail with an IOException
        try {
            sos.write("test".getBytes());
            fail("Expected IOException when writing to a closed SyslogOutputStream");
        } catch (IOException expected) {
            // Expected path – the underlying socket is closed
            assertThat(expected.getMessage(), org.hamcrest.Matchers.anyOf(
                    org.hamcrest.Matchers.containsString("closed"),
                    org.hamcrest.Matchers.containsString("Socket closed")
            ));
        }
    }
}
