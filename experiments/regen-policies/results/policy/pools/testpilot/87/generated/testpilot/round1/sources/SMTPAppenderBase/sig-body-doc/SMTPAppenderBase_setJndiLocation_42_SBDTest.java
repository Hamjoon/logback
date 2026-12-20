package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setJndiLocation_42_SBDTest {

    @Test
    public void testSetJndiLocation() throws Exception {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected String makeSubject(Object event) {
                return "dummy-subject";
            }
        };

        // Verify the default JNDI location (as defined in the source)
        Field jndiField = SMTPAppenderBase.class.getDeclaredField("jndiLocation");
        jndiField.setAccessible(true);
        String defaultLocation = (String) jndiField.get(appender);
        assertEquals("java:comp/env/mail/Session", defaultLocation);

        // Set a new JNDI location
        String newLocation = "java:global/mail/CustomSession";
        appender.setJndiLocation(newLocation);

        // Verify that the field was updated
        String updatedLocation = (String) jndiField.get(appender);
        assertEquals(newLocation, updatedLocation);
    }
}
