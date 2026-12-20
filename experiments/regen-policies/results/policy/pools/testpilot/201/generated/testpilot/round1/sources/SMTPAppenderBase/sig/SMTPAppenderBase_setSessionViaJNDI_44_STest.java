package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link SMTPAppenderBase#setSessionViaJNDI(boolean)}.
 *
 * The test uses a concrete subclass that exposes the protected
 * {@code sessionViaJNDI} flag via a public getter. This allows us to
 * verify that the setter correctly updates the internal state.
 */
public class SMTPAppenderBase_setSessionViaJNDI_44_STest {

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} that provides
     * a public accessor for the protected {@code sessionViaJNDI} field.
     */
    private static class TestableSMTPAppender extends SMTPAppenderBase<Object> {
        private static final long serialVersionUID = 1L;

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test.
        }

        public boolean isSessionViaJNDI() {
            return this.sessionViaJNDI;
        }
    }

    @Test
    public void testSetSessionViaJNDI() {
        TestableSMTPAppender appender = new TestableSMTPAppender();

        // By default the flag should be false (the default value in the class).
        assertFalse("Default sessionViaJNDI should be false", appender.isSessionViaJNDI());

        // Enable JNDI lookup.
        appender.setSessionViaJNDI(true);
        assertTrue("sessionViaJNDI should be true after setting to true", appender.isSessionViaJNDI());

        // Disable JNDI lookup again.
        appender.setSessionViaJNDI(false);
        assertFalse("sessionViaJNDI should be false after setting to false", appender.isSessionViaJNDI());
    }
}
