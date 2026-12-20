package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSMTPHost_15_SDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code getSMTPHost()} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public void setLayout(Layout<Object> layout) {
            // no‑op for the test
        }

        @Override
        public Layout<Object> getSubjectLayout() {
            return null;
        }

        @Override
        public void setSubjectLayout(Layout<Object> layout) {
            // no‑op for the test
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for the test
        }
    }

    @Test
    public void testGetSMTPHost() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the SMTP host should be null
        assertNull("Default SMTP host should be null", appender.getSMTPHost());

        // After setting a host, the getter must return the same value
        String expectedHost = "smtp.example.com";
        appender.setSMTPHost(expectedHost);
        assertEquals("SMTP host should match the value set via setSMTPHost",
                     expectedHost, appender.getSMTPHost());

        // Setting the host to null should reset the value to null
        appender.setSMTPHost(null);
        assertNull("SMTP host should be null after being set to null", appender.getSMTPHost());
    }
}
