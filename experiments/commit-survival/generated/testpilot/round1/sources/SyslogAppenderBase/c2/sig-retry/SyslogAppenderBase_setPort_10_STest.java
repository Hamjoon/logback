package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test that verifies {@link SyslogAppenderBase#setPort(int)} correctly updates the
 * internal {@code port} field.  Because {@code SyslogAppenderBase} is abstract we
 * provide a minimal concrete subclass used only for this test.
 */
public class SyslogAppenderBase_setPort_10_STest {

    /** Minimal concrete implementation of {@code SyslogAppenderBase} for testing. */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        // No additional behaviour is required for the port‑setter test.
        // All abstract members from the superclass are already implemented there.
    }

    @Test
    public void testSetPort() {
        // Arrange: create a concrete instance of the abstract class.
        TestSyslogAppender appender = new TestSyslogAppender();

        // Act: set a custom port value.
        int expectedPort = 12345;
        appender.setPort(expectedPort);

        // Assert: the getter must return the value that was set.
        assertEquals(
                "The port should be set to the value supplied to setPort()",
                expectedPort,
                appender.getPort()
        );
    }
}
