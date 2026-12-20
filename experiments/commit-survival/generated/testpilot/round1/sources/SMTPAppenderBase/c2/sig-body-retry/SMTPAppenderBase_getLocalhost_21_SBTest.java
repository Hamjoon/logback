package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getLocalhost_21_SBTest {

    @Test
    public void testGetLocalhost() {
        // Create a concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // The layout is not needed for this test, so we can safely return null.
                return null;
            }
        };

        // By default the localhost field should be null
        assertNull("Default localhost should be null", appender.getLocalhost());

        // Set a custom localhost value and verify the getter returns it
        String expectedHost = "myhost.example.com";
        appender.setLocalhost(expectedHost);
        assertEquals("Getter should return the value set via setter", expectedHost, appender.getLocalhost());
    }
}
