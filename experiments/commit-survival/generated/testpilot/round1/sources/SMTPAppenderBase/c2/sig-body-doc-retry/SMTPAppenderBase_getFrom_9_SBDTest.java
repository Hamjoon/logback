package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getFrom_9_SBDTest {

    @Test
    public void testGetFrom() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected Layout<Object> makeSubjectLayout() {
                // Not needed for this test
                return null;
            }

            @Override
            protected Layout<Object> makeBodyLayout() {
                // Not needed for this test
                return null;
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Not needed for this test
                return null;
            }

            @Override
            protected PatternLayout makeNewCcPatternLayout(String pattern) {
                // Not needed for this test
                return null;
            }

            @Override
            protected PatternLayout makeNewBccPatternLayout(String pattern) {
                // Not needed for this test
                return null;
            }

            @Override
            protected void append(Object eventObject) {
                // No‑op – not relevant for this test
            }
        };

        // By default, the "from" field should be null
        assertNull("Default from address should be null", appender.getFrom());

        // Set a specific from address and verify that getFrom returns it
        String expectedFrom = "test@example.com";
        appender.setFrom(expectedFrom);
        assertEquals("getFrom should return the value set via setFrom", expectedFrom, appender.getFrom());
    }
}
