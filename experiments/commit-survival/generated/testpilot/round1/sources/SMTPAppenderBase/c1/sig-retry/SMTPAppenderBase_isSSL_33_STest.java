package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_isSSL_33_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code isSSL()} / {@code setSSL()} methods.
     * <p>
     * The generic type parameter is {@code Object} because the real
     * {@code ILoggingEvent} class is not available on the test class‑path.
     * All abstract methods required by {@link SMTPAppenderBase} are implemented
     * as no‑ops suitable for this unit test.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected Layout<Object> makeSubjectLayout() {
            // Not needed for this test
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Not needed for this test – return a dummy layout
            return null;
        }

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op – sending email is out of scope for this unit test
        }
    }

    @Test
    public void testIsSSL() {
        DummySMTPAppender appender = new DummySMTPAppender();

        // By default the SSL flag should be false
        assertFalse("SSL should be false by default", appender.isSSL());

        // Enable SSL and verify the getter reflects the change
        appender.setSSL(true);
        assertTrue("SSL should be true after setting true", appender.isSSL());

        // Disable SSL again and verify
        appender.setSSL(false);
        assertFalse("SSL should be false after setting false", appender.isSSL());
    }
}
