package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SyslogOutputStream#getPort()}.
 */
public class SyslogOutputStream_getPort_4_SBTest {

    @Test
    public void testGetPort() throws Exception {
        // First instance with a custom port
        int customPort = 12345;
        SyslogOutputStream stream1 = new SyslogOutputStream("localhost", customPort);
        assertEquals("Port should match the value supplied to the constructor", customPort, stream1.getPort());

        // Second instance with the conventional syslog port
        int syslogPort = 514;
        SyslogOutputStream stream2 = new SyslogOutputStream("127.0.0.1", syslogPort);
        assertThat("Port should be the syslog default (514) when supplied", stream2.getPort(), Matchers.is(syslogPort));

        // Verify that two different instances report different ports
        assertNotEquals("Different instances should report different ports when constructed with different values",
                stream1.getPort(), stream2.getPort());
    }
}
