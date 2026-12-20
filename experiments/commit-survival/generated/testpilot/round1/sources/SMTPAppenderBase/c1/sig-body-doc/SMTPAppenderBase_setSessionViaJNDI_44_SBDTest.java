package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSessionViaJNDI_44_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise {@code setSessionViaJNDI(boolean)}.
     */
    private static class DummyAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need a concrete class for testing the setter.
        }
    }

    @Test
    public void testSetSessionViaJNDI() {
        DummyAppender appender = new DummyAppender();

        // By default the flag should be false (the Javadoc states the default is false)
        assertFalse("Default value of sessionViaJNDI should be false", appender.isSessionViaJNDI());

        // Turn the flag on and verify the change is reflected
        appender.setSessionViaJNDI(true);
        assertTrue("sessionViaJNDI should be true after setting to true", appender.isSessionViaJNDI());

        // Turn the flag off again and verify
        appender.setSessionViaJNDI(false);
        assertFalse("sessionViaJNDI should be false after setting to false", appender.isSessionViaJNDI());
    }
}
