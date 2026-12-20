package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test class for {@link SMTPAppenderBase#setJndiLocation(String)}.
 * The test creates an anonymous concrete instance of {@code SMTPAppenderBase},
 * invokes {@code setJndiLocation} and verifies that the private {@code jndiLocation}
 * field is updated accordingly via reflection.
 */
public class SMTPAppenderBase_setJndiLocation_42_SBTest {

    @Test
    public void testSetJndiLocation() throws Exception {
        // Create a concrete instance of the abstract SMTPAppenderBase using an anonymous subclass
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for this test
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // The concrete implementation is not needed for this test; return null.
                return null;
            }
        };

        // Define a sample JNDI location string
        String expectedJndiLocation = "java:comp/env/mail/Session";

        // Invoke the method under test
        appender.setJndiLocation(expectedJndiLocation);

        // Use reflection to access the private field 'jndiLocation'
        Field jndiField = SMTPAppenderBase.class.getDeclaredField("jndiLocation");
        jndiField.setAccessible(true);
        Object actualValue = jndiField.get(appender);

        // Verify that the field was set correctly
        assertEquals(
                "The jndiLocation field should be set to the value passed to setJndiLocation",
                expectedJndiLocation,
                actualValue);
    }
}
