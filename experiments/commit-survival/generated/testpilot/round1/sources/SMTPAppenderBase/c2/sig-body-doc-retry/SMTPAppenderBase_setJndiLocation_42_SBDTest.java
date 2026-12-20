package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setJndiLocation(String)}.
 */
public class SMTPAppenderBase_setJndiLocation_42_SBDTest {

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} so that we can
     * instantiate it. The abstract methods are implemented with dummy values
     * because the test only exercises the {@code setJndiLocation} method.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected String getSubject(Object eventObject) {
            return "dummy-subject";
        }

        @Override
        protected String getBody(Object eventObject) {
            return "dummy-body";
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout pl = new PatternLayout();
            pl.setPattern(pattern);
            // Use the same context as the appender (if any)
            pl.setContext(getContext());
            pl.start();
            return pl;
        }

        @Override
        public void start() {
            // No‑op – we do not need the full start‑up logic for this test.
        }
    }

    @Test
    public void testSetJndiLocation() throws Exception {
        DummySMTPAppender appender = new DummySMTPAppender();

        // Access the private field that stores the JNDI location.
        Field jndiField = SMTPAppenderBase.class.getDeclaredField("jndiLocation");
        jndiField.setAccessible(true);

        // Verify the default value (as defined in the source code).
        Object defaultValue = jndiField.get(appender);
        assertNotNull("Default JNDI location should not be null", defaultValue);
        assertTrue("Default JNDI location should be a String", defaultValue instanceof String);
        String defaultStr = (String) defaultValue;
        assertTrue("Default JNDI location should contain 'java:comp/env/mail/Session'",
                defaultStr.contains("java:comp/env/mail/Session"));

        // Set a new JNDI location and verify that the field is updated.
        String newLocation = "java:global/mail/CustomSession";
        appender.setJndiLocation(newLocation);
        Object updatedValue = jndiField.get(appender);
        assertEquals("JNDI location should be updated by setJndiLocation", newLocation, updatedValue);
    }
}
