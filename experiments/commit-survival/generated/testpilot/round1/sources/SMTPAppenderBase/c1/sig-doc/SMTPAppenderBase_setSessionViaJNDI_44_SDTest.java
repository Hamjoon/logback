package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setSessionViaJNDI(boolean)}.
 */
public class SMTPAppenderBase_setSessionViaJNDI_44_SDTest {

    /**
     * A minimal concrete subclass of {@link SMTPAppenderBase} so that we can
     * instantiate it. All abstract methods are stubbed out because the test
     * only concerns the {@code setSessionViaJNDI} method.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }
    }

    @Test
    public void testSetSessionViaJNDI() throws Exception {
        DummySMTPAppender appender = new DummySMTPAppender();

        // Access the private field that stores the flag.
        Field flagField = SMTPAppenderBase.class.getDeclaredField("sessionViaJNDI");
        flagField.setAccessible(true);

        // Default value should be false.
        assertFalse("sessionViaJNDI should be false by default", flagField.getBoolean(appender));

        // Set to true and verify.
        appender.setSessionViaJNDI(true);
        assertTrue("sessionViaJNDI should be true after setSessionViaJNDI(true)", flagField.getBoolean(appender));

        // Set back to false and verify again.
        appender.setSessionViaJNDI(false);
        assertFalse("sessionViaJNDI should be false after setSessionViaJNDI(false)", flagField.getBoolean(appender));
    }
}
