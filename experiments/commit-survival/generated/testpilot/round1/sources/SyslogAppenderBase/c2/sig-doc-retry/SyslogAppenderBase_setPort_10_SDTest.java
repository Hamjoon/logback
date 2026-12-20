package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link SyslogAppenderBase#setPort(int)}.
 */
public class SyslogAppenderBase_setPort_10_SDTest {

    /**
     * A minimal concrete implementation of {@link SyslogAppenderBase} that provides
     * the abstract methods required for instantiation.  The implementation does not
     * perform any real networking – it only exists so that we can test the
     * {@code setPort}/{@code getPort} behaviour.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        protected String getRemoteHost() {
            // Dummy host – not used in this test.
            return "localhost";
        }

        @Override
        protected Facility getFacility() {
            // Use a standard facility; the actual value is irrelevant for the test.
            return Facility.USER;
        }
    }

    @Test
    public void testSetPort() {
        // Use a real instance (not a mock) so that the constructor initialises the default port.
        TestSyslogAppender appender = new TestSyslogAppender();

        // Verify the default port (as defined in CoreConstants) is 514.
        int defaultPort = appender.getPort();
        assertEquals(514, defaultPort);

        // Change the port and verify the change is reflected.
        int newPort = 12345;
        appender.setPort(newPort);
        assertEquals(newPort, appender.getPort());
    }
}
