package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code stop()} method of {@link SyslogAppenderBase}.
 * It verifies that the underlying {@code OutputStream} is closed
 * and that the appender's started flag is cleared.
 */
public class SyslogAppenderBase_stop_15_SBTest {

    @Test
    public void testStop() throws Exception {
        // Arrange: create a mock SyslogOutputStream and a concrete appender instance
        SyslogOutputStream mockSos = Mockito.mock(SyslogOutputStream.class);
        TestAppender appender = new TestAppender();

        // Inject the mock SyslogOutputStream into the protected field
        appender.sos = mockSos;

        // Start the appender so that super.stop() will have work to do
        appender.start();
        assertTrue("Appender should be started before stop()", appender.isStarted());

        // Act: invoke the method under test
        appender.stop();

        // Assert: the OutputStream must be closed exactly once
        Mockito.verify(mockSos, Mockito.times(1)).close();

        // Assert: the appender must be marked as stopped
        assertFalse("Appender should be stopped after stop()", appender.isStarted());
    }

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase}
     * required for instantiation in the test.
     */
    private static class TestAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the stop() behavior.
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a default severity; the actual value is irrelevant for this test.
            return 0;
        }
    }
}
