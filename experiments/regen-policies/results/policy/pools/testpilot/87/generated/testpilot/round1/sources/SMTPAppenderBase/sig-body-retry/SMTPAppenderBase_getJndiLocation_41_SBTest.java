package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.classic.PatternLayout;

/**
 * Test for {@link SMTPAppenderBase#getJndiLocation()}.
 *
 * The original test failed because {@link SMTPAppenderBase} is abstract and
 * requires an implementation of {@code makeNewToPatternLayout(String)}.
 * This test provides a minimal concrete subclass that implements the missing
 * method (returning {@code null} as the layout is irrelevant for the JNDI
 * location test).
 */
public class SMTPAppenderBase_getJndiLocation_41_SBTest {

    @Test
    public void testGetJndiLocation() {
        // Create a concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op implementation for testing
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Layout is not needed for this test, so we return null.
                return null;
            }
        };

        // By default the JNDI location should be null
        assertNull("JNDI location should be null before it is set", appender.getJndiLocation());

        // Set a JNDI location and verify the getter returns the same value
        String expectedLocation = "java:comp/env/mail/Session";
        appender.setJndiLocation(expectedLocation);
        assertEquals("Getter should return the value set via setter", expectedLocation, appender.getJndiLocation());
    }
}
