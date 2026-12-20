package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getFrom_9_SBTest {

    @Test
    public void testGetFrom() {
        // Minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // For this test we don't need a real layout implementation
                return null;
            }
        };

        // By default the 'from' field should be null
        assertNull("Default from address should be null", appender.getFrom());

        // Set a from address and verify that getFrom returns it
        String expectedFrom = "sender@example.com";
        appender.setFrom(expectedFrom);
        assertEquals("getFrom should return the value set via setFrom", expectedFrom, appender.getFrom());
    }
}
