package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSSL_34_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code setSSL} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected String getSubject(Object event) {
            return "subject";
        }

        @Override
        protected String getBody(Object event) {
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

        // The remaining abstract methods from AppenderBase are already implemented
        // (e.g., start/stop) by the superclass, so no further code is required.
    }

    @Test
    public void testSetSSL() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Access the private/protected 'ssl' field via reflection.
        Field sslField = SMTPAppenderBase.class.getDeclaredField("ssl");
        sslField.setAccessible(true);

        // Default value should be false.
        assertFalse("SSL should be false by default", (Boolean) sslField.get(appender));

        // Set to true and verify.
        appender.setSSL(true);
        assertTrue("SSL should be true after setSSL(true)", (Boolean) sslField.get(appender));

        // Set back to false and verify again.
        appender.setSSL(false);
        assertFalse("SSL should be false after setSSL(false)", (Boolean) sslField.get(appender));
    }
}
