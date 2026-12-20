package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_isSTARTTLS_31_SBTest {

    @Test
    public void testIsSTARTTLS() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            public String getSubject() {
                return null;
            }

            @Override
            public String getFrom() {
                return null;
            }

            @Override
            public String getTo() {
                return null;
            }

            @Override
            public String getSMTPHost() {
                return null;
            }

            @Override
            public int getSMTPPort() {
                return 0;
            }

            @Override
            public Layout<Object> getLayout() {
                return null;
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // No‑op implementation for the test
                return null;
            }
        };

        // By default STARTTLS should be false
        assertFalse("STARTTLS should be false by default", appender.isSTARTTLS());

        // Enable STARTTLS and verify
        appender.setSTARTTLS(true);
        assertTrue("STARTTLS should be true after setting to true", appender.isSTARTTLS());

        // Disable STARTTLS again and verify
        appender.setSTARTTLS(false);
        assertFalse("STARTTLS should be false after setting to false", appender.isSTARTTLS());
    }
}
