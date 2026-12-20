package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSSL_34_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code setSSL(boolean)} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test
        }

        @Override
        protected void startInternal() {
            // No‑op – not needed for this test
        }

        @Override
        protected void stopInternal() {
            // No‑op – not needed for this test
        }
    }

    /**
     * Helper that uses reflection to read the private {@code ssl} field from
     * {@link SMTPAppenderBase}. The field is package‑private in the actual
     * Logback source, but using reflection makes the test robust against
     * visibility changes.
     */
    private static boolean getSslField(SMTPAppenderBase<?> appender) throws Exception {
        Field f = SMTPAppenderBase.class.getDeclaredField("ssl");
        f.setAccessible(true);
        return (boolean) f.get(appender);
    }

    @Test
    public void testSetSSL() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the SSL flag should be false (the default value in the class)
        assertFalse("SSL should be false by default", getSslField(appender));

        // Turn SSL on and verify the internal state changes
        appender.setSSL(true);
        assertTrue("SSL should be true after setSSL(true)", getSslField(appender));

        // Turn SSL off again and verify
        appender.setSSL(false);
        assertFalse("SSL should be false after setSSL(false)", getSslField(appender));
    }
}
