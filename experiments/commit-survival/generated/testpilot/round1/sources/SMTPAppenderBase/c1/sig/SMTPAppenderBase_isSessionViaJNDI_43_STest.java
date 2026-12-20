package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_isSessionViaJNDI_43_STest {

    @Test
    public void testIsSessionViaJNDI() {
        // Create a concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }
        };

        // By default no JNDI name is set → should be false
        assertFalse("Expected isSessionViaJNDI() to be false when no JNDI name is configured",
                appender.isSessionViaJNDI());

        // Set an empty JNDI name → still false
        appender.setSessionJNDIName("");
        assertFalse("Expected isSessionViaJNDI() to be false for empty JNDI name",
                appender.isSessionViaJNDI());

        // Set a non‑empty JNDI name → should be true
        appender.setSessionJNDIName("java:comp/env/mail/Session");
        assertTrue("Expected isSessionViaJNDI() to be true when a JNDI name is configured",
                appender.isSessionViaJNDI());

        // Reset to null → false again
        appender.setSessionJNDIName(null);
        assertFalse("Expected isSessionViaJNDI() to be false after resetting JNDI name to null",
                appender.isSessionViaJNDI());
    }
}
