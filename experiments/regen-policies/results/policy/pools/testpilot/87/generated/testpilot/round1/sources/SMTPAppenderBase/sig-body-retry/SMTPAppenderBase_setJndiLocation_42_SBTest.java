package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link SMTPAppenderBase#setJndiLocation(String)}.
 */
public class SMTPAppenderBase_setJndiLocation_42_SBTest {

    @Test
    public void testSetJndiLocation() throws Exception {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase.
        // Use Object as the generic type to avoid pulling in Logback‑classic classes.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected String makeSubject(Object event) {
                return null; // not needed for this test
            }

            @Override
            protected void makeBody(Object event) {
                // no‑op
            }

            @Override
            protected ch.qos.logback.core.pattern.PatternLayoutBase<Object> makeNewToPatternLayout(String pattern) {
                // The layout is irrelevant for this test; returning null is acceptable.
                return null;
            }
        };

        // The value we will set
        String expected = "java:comp/env/mail/Session";

        // Invoke the method under test
        appender.setJndiLocation(expected);

        // Try to read the value via a public getter if it exists
        String actual;
        try {
            // Most Logback versions expose a getter
            actual = (String) appender.getClass()
                    .getMethod("getJndiLocation")
                    .invoke(appender);
        } catch (NoSuchMethodException nsme) {
            // Fallback to reflection on the private field
            Field f = SMTPAppenderBase.class.getDeclaredField("jndiLocation");
            f.setAccessible(true);
            actual = (String) f.get(appender);
        }

        // Verify that the setter stored the exact string we passed
        assertEquals("The JNDI location should be stored unchanged", expected, actual);
    }
}
