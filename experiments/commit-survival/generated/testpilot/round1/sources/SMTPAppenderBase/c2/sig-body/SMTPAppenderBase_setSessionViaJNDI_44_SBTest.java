package ch.qos.logback.core.net;

import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSessionViaJNDI_44_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code setSessionViaJNDI} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<ILoggingEvent> {

        @Override
        public String getSubject() {
            return "subject";
        }

        @Override
        public String getBody() {
            return "body";
        }

        @Override
        public String getFrom() {
            return "from@example.com";
        }

        @Override
        public String getTo() {
            return "to@example.com";
        }

        // The remaining abstract methods (if any) are given default
        // implementations that are not used by this test.
        @Override
        public void start() {
            // No‑op for test
        }

        @Override
        public void stop() {
            // No‑op for test
        }
    }

    @Test
    public void testSetSessionViaJNDI() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Access the private field 'sessionViaJNDI' via reflection.
        Field sessionViaJNDIField = SMTPAppenderBase.class.getDeclaredField("sessionViaJNDI");
        sessionViaJNDIField.setAccessible(true);

        // By default the flag should be false.
        assertFalse("Default sessionViaJNDI should be false",
                (Boolean) sessionViaJNDIField.get(appender));

        // Set to true and verify.
        appender.setSessionViaJNDI(true);
        assertTrue("sessionViaJNDI should be true after setting true",
                (Boolean) sessionViaJNDIField.get(appender));

        // Set back to false and verify again.
        appender.setSessionViaJNDI(false);
        assertFalse("sessionViaJNDI should be false after setting false",
                (Boolean) sessionViaJNDIField.get(appender));
    }
}
