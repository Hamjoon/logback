package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;

import static org.junit.Assert.*;

/**
 * Tests the protected {@code postProcess(Object, OutputStream)} method of
 * {@link SyslogAppenderBase}. The method is expected to write a line separator
 * to the supplied {@link OutputStream} and then flush it.
 */
public class SyslogAppenderBase_postProcess_3_STest {

    /**
     * Verifies that {@code postProcess} writes the platform line separator
     * to the output stream and flushes the stream.
     */
    @Test
    public void testPostProcess() throws Exception {
        // Arrange: create a concrete appender that exposes postProcess
        TestSyslogAppender appender = new TestSyslogAppender();

        // Mock the OutputStream to capture interactions
        OutputStream mockOs = Mockito.mock(OutputStream.class);

        // Act: invoke the protected method via the public wrapper
        appender.callPostProcess(new Object(), mockOs);

        // Assert: the line separator bytes were written and the stream was flushed
        byte[] expected = CoreConstants.LINE_SEPARATOR.getBytes();
        Mockito.verify(mockOs).write(Mockito.eq(expected));
        Mockito.verify(mockOs).flush();
    }

    /**
     * Minimal concrete subclass of {@link SyslogAppenderBase} that
     * exposes the protected {@code postProcess} method for testing.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No-op – not needed for this test
        }

        /**
         * Required abstract method from {@link SyslogAppenderBase}.
         * For the purpose of this test the severity value is irrelevant,
         * so we simply return {@code 0}.
         */
        @Override
        protected int getSeverityForEvent(Object event) {
            return 0;
        }

        /**
         * Public wrapper that delegates to the protected {@code postProcess}
         * method of the superclass.
         */
        public void callPostProcess(Object event, OutputStream os) {
            super.postProcess(event, os);
        }
    }
}
