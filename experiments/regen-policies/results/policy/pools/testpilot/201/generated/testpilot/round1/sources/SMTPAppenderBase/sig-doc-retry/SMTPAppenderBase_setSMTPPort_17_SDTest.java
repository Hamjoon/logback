package ch.qos.logback.core.net;

import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSMTPPort_17_SDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} required for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op – we are only interested in the SMTP port handling
        }

        @Override
        protected PatternLayout<Object> makeNewToPatternLayout(String pattern) {
            // Provide a simple PatternLayout instance; the actual pattern is irrelevant for this test.
            PatternLayout<Object> layout = new PatternLayout<>();
            layout.setPattern(pattern);
            layout.start();
            return layout;
        }
    }

    @Test
    public void testSetSMTPPort() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify the default SMTP port (Logback defaults to 25)
        assertEquals("Default SMTP port should be 25", 25, appender.getSMTPPort());

        // Change the port and verify the setter updates the internal state
        int newPort = 587;
        appender.setSMTPPort(newPort);
        assertEquals("SMTP port should be updated to the value set via setSMTPPort", newPort, appender.getSMTPPort());

        // Additional sanity check with another value
        int anotherPort = 2525;
        appender.setSMTPPort(anotherPort);
        assertEquals("SMTP port should reflect the most recent value set", anotherPort, appender.getSMTPPort());
    }
}
