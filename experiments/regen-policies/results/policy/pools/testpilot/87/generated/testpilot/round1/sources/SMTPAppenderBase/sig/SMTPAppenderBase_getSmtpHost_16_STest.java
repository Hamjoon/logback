package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSmtpHost_16_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise {@code getSmtpHost()} / {@code setSmtpHost(...)}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public String getSubject() {
            return null;
        }

        @Override
        public EventEvaluator<Object> getEvaluator() {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }
    }

    @Test
    public void testGetSmtpHost() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default Logback uses "localhost" as the SMTP host.
        assertEquals("localhost", appender.getSmtpHost());

        // Changing the host via the setter should be reflected by the getter.
        String customHost = "mail.example.com";
        appender.setSmtpHost(customHost);
        assertEquals(customHost, appender.getSmtpHost());

        // Setting the host to null should result in a null return value.
        appender.setSmtpHost(null);
        assertNull(appender.getSmtpHost());
    }
}
