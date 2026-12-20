package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSMTPHost_13_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} that
     * provides the required abstract methods with no‑op implementations.
     * This allows us to instantiate the class and test the {@code setSMTPHost}
     * / {@code getSMTPHost} behaviour without pulling in the full
     * {@code logback‑classic} dependency.
     */
    private static class TestAppender extends SMTPAppenderBase<Object> {

        @Override
        protected Layout<Object> makeSubjectLayout() {
            // Not needed for this test
            return null;
        }

        @Override
        protected Layout<Object> makeBodyLayout() {
            // Not needed for this test
            return null;
        }

        @Override
        public void start() {
            // No‑op – we are not starting the appender in this unit test
        }

        @Override
        public void stop() {
            // No‑op – we are not stopping the appender in this unit test
        }
    }

    @Test
    public void testSetSMTPHost() {
        TestAppender appender = new TestAppender();

        // Normal, non‑null value
        String host = "smtp.example.org";
        appender.setSMTPHost(host);
        assertEquals("SMTP host should be stored correctly", host, appender.getSMTPHost());

        // Setting the host to null should clear the stored value
        appender.setSMTPHost(null);
        assertNull("SMTP host should be null after setting null", appender.getSMTPHost());
    }
}
