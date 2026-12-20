package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.layout.PatternLayout;

/**
 * Fixed test for {@link SMTPAppenderBase#setJndiLocation(String)}.
 * The abstract {@code SMTPAppenderBase} requires implementation of both
 * {@code append(E)} and {@code makeNewToPatternLayout(String)}.  The test
 * provides a minimal concrete subclass that implements the latter with a
 * simple stub.
 */
public class SMTPAppenderBase_setJndiLocation_42_SBTest {

    @Test
    public void testSetJndiLocation() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op – we only need the setter/getter behaviour
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Return a dummy PatternLayout; it is never used in this test.
                PatternLayout layout = new PatternLayout();
                layout.setPattern(pattern);
                layout.start();
                return layout;
            }
        };

        // Verify that a non‑null value is stored correctly
        String location = "java:comp/env/mail/Session";
        appender.setJndiLocation(location);
        assertEquals("JNDI location should be set to the provided value",
                     location, appender.getJndiLocation());

        // Verify that setting null clears the field
        appender.setJndiLocation(null);
        assertNull("JNDI location should be null after setting null",
                   appender.getJndiLocation());
    }
}
