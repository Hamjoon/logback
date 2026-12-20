package ch.qos.logback.core.net;

import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link SMTPAppenderBase#setJndiLocation(String)}.
 */
public class SMTPAppenderBase_setJndiLocation_42_SBTest {

    @Test
    public void testSetJndiLocation() throws Exception {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<ILoggingEvent> appender = new SMTPAppenderBase<ILoggingEvent>() {
            @Override
            protected String makeSubject(ILoggingEvent event) {
                return null; // not needed for this test
            }

            @Override
            protected void makeBody(ILoggingEvent event) {
                // no‑op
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
