package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SyslogAppenderBase#start()}.
 */
public class SyslogAppenderBase_start_1_STest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it for testing. The {@code append} method is a no‑op because the
     * test only verifies the behaviour of {@code start()}.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op for the purpose of this test
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a default severity (e.g., LOG_INFO). The exact value is irrelevant for this test.
            return 6; // corresponds to LOG_INFO in syslog
        }
    }

    @Test
    public void testStart() {
        // Arrange: create the appender and provide the mandatory configuration.
        TestSyslogAppender appender = new TestSyslogAppender();
        appender.setName("TEST");
        appender.setSyslogHost("localhost");

        @SuppressWarnings("unchecked")
        Layout<Object> layout = (Layout<Object>) Mockito.mock(Layout.class);
        Mockito.when(layout.doLayout(Mockito.any())).thenReturn("test message");
        appender.setLayout(layout);

        // Act: invoke the method under test.
        appender.start();

        // Assert: the appender should be marked as started when required properties are set.
        assertTrue("Appender should be started when syslogHost and layout are configured", appender.isStarted());
    }
}
