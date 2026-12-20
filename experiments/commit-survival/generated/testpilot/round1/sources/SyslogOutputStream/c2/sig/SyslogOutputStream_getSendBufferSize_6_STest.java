package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SyslogOutputStream#getSendBufferSize()}.
 */
public class SyslogOutputStream_getSendBufferSize_6_STest {

    @Test
    public void testGetSendBufferSize() throws Exception {
        // Use a loop‑back address and an arbitrary (unused) port.
        // The default constructor creates a UDP based SyslogOutputStream.
        SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", 0);
        try {
            int sendBufferSize = sos.getSendBufferSize();
            // The underlying socket should report a positive buffer size.
            assertThat("Send buffer size should be greater than zero", sendBufferSize,
                    Matchers.greaterThan(0));
        } finally {
            // Ensure the underlying socket is released.
            sos.close();
        }
    }
}
