package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSubject_12_SDTest {

    @Test
    public void testSetSubject() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // The test does not need a real PatternLayout, so we can safely return null.
                // In a real scenario you would create and configure a PatternLayout here.
                return null;
            }
        };

        // Initially the subject should be null
        assertNull("Subject should be null before being set", appender.getSubject());

        // Set a non‑null subject and verify it is stored correctly
        String expectedSubject = "Test Subject";
        appender.setSubject(expectedSubject);
        assertEquals("Subject should match the value set via setSubject", expectedSubject, appender.getSubject());

        // Set the subject to null and verify the field is cleared
        appender.setSubject(null);
        assertNull("Subject should be null after setting it to null", appender.getSubject());
    }
}
