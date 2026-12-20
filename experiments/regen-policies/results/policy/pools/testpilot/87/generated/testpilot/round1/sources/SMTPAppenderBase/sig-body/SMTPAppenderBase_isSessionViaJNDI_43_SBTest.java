package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_isSessionViaJNDI_43_SBTest {

    /**
     * A concrete implementation of {@link SMTPAppenderBase} that exposes a
     * setter for the protected {@code sessionViaJNDI} field. This allows the
     * test to manipulate the internal state without resorting to reflection.
     */
    private static class TestAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we never actually log anything in this test.
        }

        /** Setter used only by the test. */
        void setSessionViaJNDI(boolean value) {
            this.sessionViaJNDI = value;
        }
    }

    @Test
    public void testIsSessionViaJNDI() {
        TestAppender appender = new TestAppender();

        // By default the flag should be false.
        assertFalse("Default sessionViaJNDI should be false", appender.isSessionViaJNDI());

        // Set the flag to true and verify the getter reflects the change.
        appender.setSessionViaJNDI(true);
        assertTrue("sessionViaJNDI should be true after setting it", appender.isSessionViaJNDI());

        // Set the flag back to false and verify again.
        appender.setSessionViaJNDI(false);
        assertFalse("sessionViaJNDI should be false after resetting it", appender.isSessionViaJNDI());
    }
}
