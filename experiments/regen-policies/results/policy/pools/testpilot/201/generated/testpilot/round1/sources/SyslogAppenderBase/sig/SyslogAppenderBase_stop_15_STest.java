package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code stop()} method of {@link SyslogAppenderBase}.
 * The test verifies that:
 * <ul>
 *   <li>The underlying {@link SyslogOutputStream} is closed.</li>
 *   <li>The appender's started flag is cleared after stop.</li>
 * </ul>
 */
public class SyslogAppenderBase_stop_15_STest {

    /**
     * A minimal concrete subclass that allows us to inject a mocked
     * {@link SyslogOutputStream} via {@code createOutputStream()}.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        private final SyslogOutputStream mockedStream;

        TestSyslogAppender(SyslogOutputStream mockedStream) {
            this.mockedStream = mockedStream;
        }

        @Override
        protected SyslogOutputStream createOutputStream() {
            // The real implementation would create a socket‑based stream.
            // Here we simply return the mock supplied by the test.
            return mockedStream;
        }
    }

    @Test
    public void testStop() {
        // ------------------------------------------------------------
        // Arrange – create a mock SyslogOutputStream and a mock Layout
        // ------------------------------------------------------------
        SyslogOutputStream mockStream = Mockito.mock(SyslogOutputStream.class);
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        Mockito.when(mockLayout.doLayout(Mockito.any())).thenReturn("test-message");

        // ------------------------------------------------------------
        // Create the appender, inject the mocks and start it
        // ------------------------------------------------------------
        TestSyslogAppender appender = new TestSyslogAppender(mockStream);
        appender.setLayout(mockLayout);
        appender.start();

        // sanity check – the appender should be started
        assertTrue("Appender should be started after start()", appender.isStarted());

        // ------------------------------------------------------------
        // Act – invoke stop()
        // ------------------------------------------------------------
        appender.stop();

        // ------------------------------------------------------------
        // Assert – verify expected interactions and state
        // ------------------------------------------------------------
        // The underlying stream must be closed exactly once
        Mockito.verify(mockStream, Mockito.times(1)).close();

        // The appender must no longer be marked as started
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }
}
