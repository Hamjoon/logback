package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getJndiLocation_41_STest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected String makeSubject(Object event) {
            // Not needed for this test
            return null;
        }

        @Override
        protected String makeBody(Object event) {
            // Not needed for this test
            return null;
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            // Simple implementation sufficient for the test – creates a PatternLayout,
            // sets the pattern and starts it.
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            // The context is provided by AppenderBase
            layout.setContext(getContext());
            layout.start();
            return layout;
        }
    }

    @Test
    public void testGetJndiLocation() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the JNDI location should be null
        assertNull("JNDI location should be null before it is set", appender.getJndiLocation());

        // Set a JNDI location and verify that the getter returns the same value
        String expectedLocation = "java:comp/env/mail/Session";
        appender.setJndiLocation(expectedLocation);
        assertEquals("JNDI location should match the value set via setJndiLocation",
                expectedLocation, appender.getJndiLocation());

        // Changing the value should be reflected as well
        String newLocation = "java:global/mail/Session";
        appender.setJndiLocation(newLocation);
        assertEquals("JNDI location should be updated after a second setJndiLocation call",
                newLocation, appender.getJndiLocation());
    }
}
