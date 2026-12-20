package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setJndiLocation(String)}.
 */
public class SMTPAppenderBase_setJndiLocation_42_SBTest {

    @Test
    public void testSetJndiLocation() throws Exception {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase.
        // All abstract methods must be implemented, even if they are not used
        // by the test.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected String getSubject(Object event) {
                return null;
            }

            @Override
            protected String getBody(Object event) {
                return null;
            }

            @Override
            protected PatternLayout<Object> makeNewToPatternLayout(String pattern) {
                // A simple, non‑null implementation sufficient for the test.
                PatternLayout<Object> pl = new PatternLayout<>();
                pl.setPattern(pattern);
                // The context is required for a proper start; using the appender's
                // context avoids NPEs if the layout is ever started.
                pl.setContext(getContext());
                pl.start();
                return pl;
            }
        };

        // 1. Verify that a non‑null JNDI location is stored correctly.
        String expectedLocation = "java:comp/env/mail/Session";
        appender.setJndiLocation(expectedLocation);

        // Use reflection to read the private field (in case a public getter does not exist).
        Field jndiField = SMTPAppenderBase.class.getDeclaredField("jndiLocation");
        jndiField.setAccessible(true);
        String actualLocation = (String) jndiField.get(appender);
        assertEquals("The JNDI location should be stored exactly as supplied",
                expectedLocation, actualLocation);

        // 2. Verify that setting the location to null clears the field.
        appender.setJndiLocation(null);
        String clearedLocation = (String) jndiField.get(appender);
        assertNull("Setting a null JNDI location should result in a null field value",
                clearedLocation);
    }
}
