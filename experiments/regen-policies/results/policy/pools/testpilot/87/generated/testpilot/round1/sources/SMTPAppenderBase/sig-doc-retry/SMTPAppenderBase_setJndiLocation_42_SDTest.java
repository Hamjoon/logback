package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setJndiLocation(String)}.
 */
public class SMTPAppenderBase_setJndiLocation_42_SDTest {

    @Test
    public void testSetJndiLocation() throws Exception {
        // Create a concrete instance of the generic class by providing an implementation
        // for the abstract makeNewToPatternLayout method.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // For the purpose of this test the layout is not used, so returning null is fine.
                return null;
            }
        };

        // Verify the default JNDI location (as defined in the source code).
        // The default is "java:comp/env/mail/Session".
        // Use reflection because the field is private and there is no public getter.
        Field jndiField = SMTPAppenderBase.class.getDeclaredField("jndiLocation");
        jndiField.setAccessible(true);
        String defaultLocation = (String) jndiField.get(appender);
        assertEquals("java:comp/env/mail/Session", defaultLocation);

        // Set a new JNDI location.
        String newLocation = "java:global/mail/CustomSession";
        appender.setJndiLocation(newLocation);

        // Verify that the field was updated.
        String updatedLocation = (String) jndiField.get(appender);
        assertEquals(newLocation, updatedLocation);
    }
}
