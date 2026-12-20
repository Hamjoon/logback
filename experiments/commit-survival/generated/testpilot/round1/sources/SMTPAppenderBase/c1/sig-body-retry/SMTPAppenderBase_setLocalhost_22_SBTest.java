package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setLocalhost_22_SBTest {

    // Minimal concrete implementation of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        // The only abstract method that must be implemented.
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout pl = new PatternLayout();
            pl.setPattern(pattern);
            return pl;
        }

        // The other abstract‑looking methods in the original test are actually
        // concrete in SMTPAppenderBase, so we do not need to override them.
        // They are left out intentionally – the test only cares about the
        // localhost property.
    }

    @Test
    public void testSetLocalhost() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Initially, localhost should be null (default state)
        assertNull("Default localhost should be null", appender.getLocalhost());

        // Set a specific localhost value
        String expectedHost = "mail.example.com";
        appender.setLocalhost(expectedHost);

        // Verify that the value was stored correctly
        assertEquals("Localhost should be set to the provided value", expectedHost, appender.getLocalhost());

        // Setting to null should clear the value
        appender.setLocalhost(null);
        assertNull("Localhost should be null after setting to null", appender.getLocalhost());
    }
}
