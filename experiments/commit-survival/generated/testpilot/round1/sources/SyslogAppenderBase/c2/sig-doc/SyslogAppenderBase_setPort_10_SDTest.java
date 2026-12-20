package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SyslogAppenderBase#setPort(int)}.
 */
public class SyslogAppenderBase_setPort_10_SDTest {

    @Test
    public void testSetPort() {
        // Create a real‑method mock of the abstract SyslogAppenderBase.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Verify the default port (as defined in CoreConstants) is 514.
        int defaultPort = appender.getPort();
        assertEquals(514, defaultPort);

        // Change the port and verify the change is reflected.
        int newPort = 12345;
        appender.setPort(newPort);
        assertEquals(newPort, appender.getPort());
    }
}
