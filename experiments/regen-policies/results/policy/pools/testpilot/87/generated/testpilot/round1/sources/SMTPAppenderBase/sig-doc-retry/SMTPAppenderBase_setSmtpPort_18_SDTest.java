package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpPort_18_SDTest {

    @Test
    public void testSetSmtpPort() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase.
        // Only the abstract makeNewToPatternLayout method needs to be implemented
        // for the class to be instantiable; the other functionality is not required
        // for this test.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // The layout is irrelevant for this test, so we simply return null.
                return null;
            }
        };

        // Verify the default SMTP port (as defined in SMTPAppenderBase) is 25
        assertEquals("Default SMTP port should be 25", 25, appender.getSmtpPort());

        // Change the SMTP port using the setter
        int newPort = 587;
        appender.setSmtpPort(newPort);

        // Verify that the getter now returns the newly set value
        assertEquals("SMTP port should be updated to the value set via setSmtpPort",
                     newPort, appender.getSmtpPort());
    }
}
