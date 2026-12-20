package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code postProcess(Object, OutputStream)} method of
 * {@link SyslogAppenderBase}. The method is expected to write the line separator
 * defined in {@link CoreConstants#LINE_SEPARATOR} to the supplied {@link OutputStream}.
 */
public class SyslogAppenderBase_postProcess_3_SBTest {

    /**
     * Concrete subclass exposing the protected {@code postProcess} method for testing.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        // Minimal implementations of abstract methods required by SyslogAppenderBase.

        public String getRemoteHost() {
            return null;
        }

        public int getPort() {
            return 0;
        }

        public String getFacility() {
            return null;
        }

        public String getSuffixPattern() {
            return null;
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a default severity (e.g., INFO = 6) – the actual value is irrelevant for this test.
            return 6;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for this test.
        }

        // Helper to invoke the protected method from the test.
        void invokePostProcess(Object event, OutputStream os) {
            super.postProcess(event, os);
        }
    }

    @Test
    public void testPostProcess() {
        // Arrange
        TestSyslogAppender appender = new TestSyslogAppender();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Object dummyEvent = new Object();

        // Act
        appender.invokePostProcess(dummyEvent, baos);

        // Assert
        String written = baos.toString();
        assertEquals("SyslogAppenderBase.postProcess should write exactly the line separator",
                CoreConstants.LINE_SEPARATOR, written);
    }
}
