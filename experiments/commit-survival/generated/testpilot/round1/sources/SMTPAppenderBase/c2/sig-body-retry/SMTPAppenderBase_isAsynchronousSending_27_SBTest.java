package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_isAsynchronousSending_27_SBTest {

    @Test
    public void testIsAsynchronousSending() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }

            // The abstract method that SMTPAppenderBase requires.
            // For the purpose of this test the implementation can be a simple stub.
            @Override
            protected Object makeNewToPatternLayout(String pattern) {
                // Returning null is sufficient because the test never uses the layout.
                return null;
            }
        };

        // By default the flag should be false
        assertFalse("Default asynchronousSending should be false", appender.isAsynchronousSending());

        // Set to true and verify the getter reflects the change
        appender.setAsynchronousSending(true);
        assertTrue("asynchronousSending should be true after setter", appender.isAsynchronousSending());

        // Set back to false and verify again
        appender.setAsynchronousSending(false);
        assertFalse("asynchronousSending should be false after resetting", appender.isAsynchronousSending());
    }
}
