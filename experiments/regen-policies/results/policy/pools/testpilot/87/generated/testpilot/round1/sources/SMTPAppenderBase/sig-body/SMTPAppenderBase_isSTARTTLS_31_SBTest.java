package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_isSTARTTLS_31_SBTest {

    @Test
    public void testIsSTARTTLS() {
        // Create a concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No-op for testing
            }
        };

        // By default the starttls flag should be false
        assertFalse("STARTTLS should be false by default", appender.isSTARTTLS());

        // Enable STARTTLS and verify the getter reflects the change
        appender.setSTARTTLS(true);
        assertTrue("STARTTLS should be true after setting it", appender.isSTARTTLS());

        // Disable STARTTLS again and verify
        appender.setSTARTTLS(false);
        assertFalse("STARTTLS should be false after resetting it", appender.isSTARTTLS());
    }
}
