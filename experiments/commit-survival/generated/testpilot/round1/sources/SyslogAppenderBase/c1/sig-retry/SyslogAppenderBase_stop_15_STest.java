package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SyslogAppenderBase_stop_15_STest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} required for testing.
     */
    private static class TestAppender extends SyslogAppenderBase<Object> {
        @Override
        protected int getSeverityForEvent(Object event) {
            // Simple stub – the actual value is irrelevant for this test.
            return 0;
        }
    }

    @Test
    public void testStop() throws Exception {
        // Create a concrete SyslogAppenderBase instance.
        SyslogAppenderBase<Object> appender = new TestAppender();

        // Mock the SyslogOutputStream that the appender should close.
        SyslogOutputStream mockOutputStream = mock(SyslogOutputStream.class);

        // Inject the mock into the appender via reflection.
        Field outputStreamField = SyslogAppenderBase.class.getDeclaredField("outputStream");
        outputStreamField.setAccessible(true);
        outputStreamField.set(appender, mockOutputStream);

        // Mark the appender as started (the private 'started' field lives in AppenderBase).
        Field startedField = AppenderBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(appender, true);

        // Verify pre‑condition.
        assertTrue("Appender should be reported as started before stop()", appender.isStarted());

        // Call the method under test.
        appender.stop();

        // Verify that the output stream was closed exactly once.
        verify(mockOutputStream, times(1)).close();

        // After stop the appender must report not started.
        assertFalse("Appender should report not started after stop()", appender.isStarted());
    }
}
