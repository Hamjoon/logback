package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getJndiLocation_41_STest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected String makeSubject(Object event) {
            return "dummy-subject";
        }

        @Override
        protected String makeBody(Object event) {
            return "dummy-body";
        }

        // The abstract method that was missing in the original test.
        // It is not used by this test, so a simple stub returning null is sufficient.
        @Override
        protected ch.qos.logback.classic.PatternLayout makeNewToPatternLayout(String pattern) {
            return null;
        }
    }

    @Test
    public void testGetJndiLocation() {
        DummySMTPAppender appender = new DummySMTPAppender();

        // By default the JNDI location should be null
        assertNull("JNDI location should be null before being set", appender.getJndiLocation());

        // Set a JNDI location and verify that the getter returns the same value
        String expectedLocation = "java:comp/env/mail/Session";
        appender.setJndiLocation(expectedLocation);
        assertEquals("Getter should return the value set via setter", expectedLocation, appender.getJndiLocation());

        // Setting it to null should result in a null return value again
        appender.setJndiLocation(null);
        assertNull("JNDI location should be null after being set to null", appender.getJndiLocation());
    }
}
