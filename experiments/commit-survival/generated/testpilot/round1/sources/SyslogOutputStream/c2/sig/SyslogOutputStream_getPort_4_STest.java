package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SyslogOutputStream#getPort()}.
 */
public class SyslogOutputStream_getPort_4_STest {

    @Test
    public void testGetPort() throws Exception {
        // First instance with the well‑known syslog port
        int expectedPort1 = 514;
        SyslogOutputStream sos1 = new SyslogOutputStream("localhost", expectedPort1);
        try {
            assertEquals("Port should match the value supplied to the constructor", expectedPort1, sos1.getPort());
        } finally {
            sos1.close();
        }

        // Second instance with an arbitrary non‑standard port
        int expectedPort2 = 12345;
        SyslogOutputStream sos2 = new SyslogOutputStream("127.0.0.1", expectedPort2);
        try {
            assertThat("Port should be correctly reported for any valid value",
                       sos2.getPort(), Matchers.is(expectedPort2));
        } finally {
            sos2.close();
        }
    }
}
