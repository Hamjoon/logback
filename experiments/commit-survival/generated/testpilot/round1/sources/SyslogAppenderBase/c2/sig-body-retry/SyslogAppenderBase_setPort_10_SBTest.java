package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SyslogAppenderBase#setPort(int)}.
 */
public class SyslogAppenderBase_setPort_10_SBTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and exercise the {@code setPort} method.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need a concrete class for testing the setter.
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a default severity; the actual value is irrelevant for this test.
            return 0;
        }
    }

    @Test
    public void testSetPort() throws Exception {
        TestSyslogAppender appender = new TestSyslogAppender();

        // Verify that a normal positive port value is stored correctly.
        int normalPort = 514;
        appender.setPort(normalPort);
        Field portField = SyslogAppenderBase.class.getDeclaredField("port");
        portField.setAccessible(true);
        int storedPort = (int) portField.get(appender);
        assertEquals("Port should be set to the value passed to setPort()", normalPort, storedPort);

        // Verify that a negative port value is also stored (the method does not validate).
        int negativePort = -1;
        appender.setPort(negativePort);
        storedPort = (int) portField.get(appender);
        assertEquals("Port should reflect the negative value set via setPort()", negativePort, storedPort);
    }
}
