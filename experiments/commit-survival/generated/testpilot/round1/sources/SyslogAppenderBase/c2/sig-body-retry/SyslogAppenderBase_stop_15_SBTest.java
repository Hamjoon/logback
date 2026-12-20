package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.times;

/**
 * Tests the {@code stop()} implementation of {@link SyslogAppenderBase}.
 * The test verifies that the underlying {@code OutputStream} (sos) is closed
 * and that the appender's started flag is cleared by the call to {@code super.stop()}.
 */
public class SyslogAppenderBase_stop_15_SBTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} required for testing.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 514;
        }

        @Override
        public String getFacility() {
            return "LOCAL0";
        }

        @Override
        public String getSuffixPattern() {
            return "%msg";
        }

        @Override
        public Layout<Object> getLayout() {
            // Layout is not used in this test; return null.
            return null;
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Severity is irrelevant for this test; return a default value.
            return 0;
        }
    }

    @Test
    public void testStop() throws Exception {
        // Arrange ------------------------------------------------------------
        TestSyslogAppender appender = new TestSyslogAppender();

        // Mock the OutputStream that SyslogAppenderBase would close.
        OutputStream mockSos = Mockito.mock(OutputStream.class);

        // Inject the mock OutputStream into the private/protected field 'sos'.
        Field sosField = SyslogAppenderBase.class.getDeclaredField("sos");
        sosField.setAccessible(true);
        sosField.set(appender, mockSos);

        // Mark the appender as started so that super.stop() will have an effect.
        Field startedField = AppenderBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(appender, true);

        // Act ----------------------------------------------------------------
        appender.stop();

        // Assert -------------------------------------------------------------
        // Verify that the mock OutputStream's close() method was invoked exactly once.
        Mockito.verify(mockSos, times(1)).close();

        // After stop() the appender should no longer be started.
        assertFalse("Appender should be stopped", appender.isStarted());
    }
}
