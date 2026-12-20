package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_isSessionViaJNDI_43_SBTest {

    /**
     * Verify that {@link SMTPAppenderBase#isSessionViaJNDI()} returns the value
     * set via {@link SMTPAppenderBase#setSessionViaJNDI(boolean)}.
     */
    @Test
    public void testIsSessionViaJNDI() {
        // Create a concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // Not needed for this test – return a dummy value
                return null;
            }
        };

        // By default the flag should be false (the default value in the class)
        assertFalse("Default sessionViaJNDI should be false", appender.isSessionViaJNDI());

        // Set the flag to true and verify the getter reflects the change
        appender.setSessionViaJNDI(true);
        assertTrue("sessionViaJNDI should be true after setter", appender.isSessionViaJNDI());

        // Set the flag back to false and verify again
        appender.setSessionViaJNDI(false);
        assertFalse("sessionViaJNDI should be false after resetting", appender.isSessionViaJNDI());
    }
}
