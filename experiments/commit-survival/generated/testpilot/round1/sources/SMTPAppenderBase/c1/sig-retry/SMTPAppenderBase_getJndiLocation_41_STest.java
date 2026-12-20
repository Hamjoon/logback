package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getJndiLocation_41_STest {

    @Test
    public void testGetJndiLocation() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected Layout<Object> makeSubjectLayout() {
                return null; // not needed for this test
            }

            @Override
            protected Layout<Object> makeBodyLayout() {
                return null; // not needed for this test
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // not needed for this test; return null to satisfy abstract contract
                return null;
            }
        };

        // By default the JNDI location should be null
        assertNull("Default JNDI location should be null", appender.getJndiLocation());

        // Set a JNDI location and verify the getter returns the same value
        String expectedLocation = "java:comp/env/mail/Session";
        appender.setJndiLocation(expectedLocation);
        assertEquals("Getter should return the value set via setter",
                expectedLocation, appender.getJndiLocation());

        // Setting it to null should result in a null return again
        appender.setJndiLocation(null);
        assertNull("JNDI location should be null after setting null", appender.getJndiLocation());
    }
}
