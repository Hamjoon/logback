package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.SMTPAppenderBase;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSessionViaJNDI_44_SDTest {

    /**
     * Verifies that {@link SMTPAppenderBase#setSessionViaJNDI(boolean)} correctly
     * updates the internal {@code sessionViaJNDI} flag. The flag is private, so
     * the test accesses it via reflection.
     */
    @Test
    public void testSetSessionViaJNDI() throws Exception {
        // Create a minimal concrete implementation of the abstract SMTPAppenderBase
        SMTPAppenderBase<ILoggingEvent> appender = new SMTPAppenderBase<ILoggingEvent>() {
            @Override
            protected String getSubject() {
                return "test-subject";
            }

            @Override
            protected void append(ILoggingEvent eventObject) {
                // No‑op for the purpose of this test
            }
        };

        // Obtain the private field that stores the flag
        Field flagField = SMTPAppenderBase.class.getDeclaredField("sessionViaJNDI");
        flagField.setAccessible(true);

        // Default value must be false
        assertFalse("sessionViaJNDI should be false by default", (Boolean) flagField.get(appender));

        // Set to true and verify
        appender.setSessionViaJNDI(true);
        assertTrue("sessionViaJNDI should be true after setSessionViaJNDI(true)",
                (Boolean) flagField.get(appender));

        // Set back to false and verify again
        appender.setSessionViaJNDI(false);
        assertFalse("sessionViaJNDI should be false after setSessionViaJNDI(false)",
                (Boolean) flagField.get(appender));
    }
}
