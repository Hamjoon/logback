package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSMTPPort_17_SDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} required for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected Layout<Object> makeSubjectLayout() {
            return null; // not needed for this test
        }

        @Override
        protected Layout<Object> makeBodyLayout() {
            return null; // not needed for this test
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op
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
