package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

/**
 * Tests the protected {@code postProcess(Object, OutputStream)} method of
 * {@link SyslogAppenderBase}. The method is exercised through a concrete
 * subclass that exposes it as a public method.
 */
public class SyslogAppenderBase_postProcess_3_SBTest {

    /**
     * Minimal concrete subclass that makes {@code postProcess} accessible and
     * provides a trivial implementation of the abstract {@code getSeverityForEvent}
     * method required by {@link SyslogAppenderBase}.
     */
    private static class TestableSyslogAppender extends SyslogAppenderBase<Object> {

        /** Exposes the protected {@code postProcess} method for testing. */
        void publicPostProcess(Object event, OutputStream os) {
            super.postProcess(event, os);
        }

        /** Required abstract method – severity is irrelevant for this test. */
        @Override
        protected int getSeverityForEvent(Object event) {
            // Return a dummy severity (e.g., LOG_INFO = 6). Any value is acceptable.
            return 6;
        }

        // The abstract methods of AppenderBase are not needed for this test.
        @Override
        public void start() {
            // Initialise the charset used by the base class.
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }
    }

    @Test
    public void testPostProcess() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – a mock Layout that returns a known string, and a real
        // ByteArrayOutputStream to capture what the appender writes.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        Mockito.when(mockLayout.doLayout(Mockito.any())).thenReturn("hello");

        TestableSyslogAppender appender = new TestableSyslogAppender();
        appender.setLayout(mockLayout);
        appender.start(); // initialise internal state (e.g., charset)

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Object dummyEvent = new Object();

        // --------------------------------------------------------------------
        // Act – first call with a non‑null layout result.
        // --------------------------------------------------------------------
        appender.publicPostProcess(dummyEvent, baos);

        // --------------------------------------------------------------------
        // Assert – the message plus the line separator should be written.
        // --------------------------------------------------------------------
        String expected = "hello" + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, baos.toString());

        // --------------------------------------------------------------------
        // Act – second call where the layout returns null.
        // --------------------------------------------------------------------
        Mockito.when(mockLayout.doLayout(Mockito.any())).thenReturn(null);
        baos.reset();
        appender.publicPostProcess(dummyEvent, baos);

        // --------------------------------------------------------------------
        // Assert – only the line separator (no message) should be written.
        // --------------------------------------------------------------------
        assertEquals(CoreConstants.LINE_SEPARATOR, baos.toString());
    }
}
