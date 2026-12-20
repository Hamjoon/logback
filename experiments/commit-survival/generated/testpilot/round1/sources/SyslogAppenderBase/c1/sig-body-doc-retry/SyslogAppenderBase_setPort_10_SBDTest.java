package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SyslogAppenderBase#setPort(int)}.
 */
public class SyslogAppenderBase_setPort_10_SBDTest {

    /**
     * Verifies that {@code setPort(int)} stores the supplied value in the
     * internal {@code port} field. The test uses a concrete subclass of the
     * abstract {@link SyslogAppenderBase} and reflection to read the field,
     * because {@code SyslogAppenderBase} does not expose a public getter for the
     * port.
     */
    @Test
    public void testSetPort() throws Exception {
        // Arrange: create a minimal concrete implementation of SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected Severity getSeverityForEvent(Object eventObject) {
                // Return a default severity; the actual value is irrelevant for this test
                return Severity.INFO;
            }

            @Override
            public void start() {
                // no‑op for testing
            }

            @Override
            public void stop() {
                // no‑op for testing
            }
        };

        // Act: set a custom port value
        int expectedPort = 12345;
        appender.setPort(expectedPort);

        // Assert: the private field "port" now holds the expected value
        Field portField = SyslogAppenderBase.class.getDeclaredField("port");
        portField.setAccessible(true);
        int actualPort = (int) portField.get(appender);
        assertEquals("Port should be set to the value passed to setPort()", expectedPort, actualPort);
    }
}
