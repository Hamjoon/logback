package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getFrom_9_STest {

    @Test
    public void testGetFrom() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String toPattern) {
                // The test does not need a real layout, so we can safely return null.
                // If a non‑null layout were required, we could instantiate and start one here.
                return null;
            }
        };

        // 1. When no value has been set, getFrom() should return null
        assertNull("Expected getFrom() to return null before a value is set", appender.getFrom());

        // 2. After setting a value via setFrom, getFrom() must return the same value
        String expectedFrom = "tester@example.com";
        appender.setFrom(expectedFrom);
        assertEquals("getFrom() should return the value supplied to setFrom()", expectedFrom, appender.getFrom());
    }
}
