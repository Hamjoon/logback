package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.classic.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSMTPHost_13_SBTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code setSMTPHost} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) throws Exception {
            // No‑op for testing purposes.
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            // Create a simple PatternLayout that can be used by the base class.
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            // The context is required for the layout to start correctly.
            layout.setContext(getContext());
            layout.start();
            return layout;
        }
    }

    @Test
    public void testSetSMTPHost() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Normal (non‑null) host value
        String host = "smtp.example.com";
        appender.setSMTPHost(host);
        assertEquals("SMTP host should be set to the value passed to setSMTPHost",
                     host, appender.getSmtpHost());

        // Null host value – the setter should accept it and store null
        appender.setSMTPHost(null);
        assertNull("SMTP host should be null after setting a null value", appender.getSmtpHost());
    }
}
