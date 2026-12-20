package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Test for {@link SMTPAppenderBase#setJndiLocation(String)}.
 */
public class SMTPAppenderBase_setJndiLocation_42_STest {

    @Test
    public void testSetJndiLocation() throws Exception {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected String makeSubjectStr(Object event) {
                return null;
            }

            @Override
            protected String makeBody(Object event) {
                return null;
            }

            @Override
            protected PatternLayoutBase<Object> makeNewToPatternLayout(String pattern) {
                // Not needed for this test – return a dummy implementation
                return new PatternLayoutBase<Object>() {
                    @Override
                    public String doLayout(Object event) {
                        return null;
                    }
                };
            }
        };

        // Access the private field that stores the JNDI location
        Field jndiField = SMTPAppenderBase.class.getDeclaredField("jndiLocation");
        jndiField.setAccessible(true);

        // Initially the field should be null
        assertNull("Initial jndiLocation should be null", jndiField.get(appender));

        // Set a non‑null JNDI location and verify the field is updated
        String testLocation = "java:comp/env/mail/Session";
        appender.setJndiLocation(testLocation);
        assertEquals("jndiLocation should be set to the provided value",
                testLocation, jndiField.get(appender));

        // Set the location to null again and verify it is cleared
        appender.setJndiLocation(null);
        assertNull("jndiLocation should be null after setting null", jndiField.get(appender));
    }
}
