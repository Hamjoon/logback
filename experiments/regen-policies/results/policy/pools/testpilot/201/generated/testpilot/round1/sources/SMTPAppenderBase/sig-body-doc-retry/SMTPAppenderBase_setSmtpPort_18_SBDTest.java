package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpPort_18_SBDTest {

    @Test
    public void testSetSmtpPort() throws Exception {
        // Create an anonymous concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override public void start() {}
            @Override public void stop() {}

            // The abstract method that must be implemented for the class to be concrete.
            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // For this test the layout is not needed, so we can safely return null.
                return null;
            }
        };

        // Access the protected smtpPort field via reflection
        Field smtpPortField = SMTPAppenderBase.class.getDeclaredField("smtpPort");
        smtpPortField.setAccessible(true);

        // Verify the default value (as defined in the source: 25)
        int defaultPort = (int) smtpPortField.get(appender);
        assertEquals("Default SMTP port should be 25", 25, defaultPort);

        // Change the port using the setter under test
        int newPort = 587;
        appender.setSmtpPort(newPort);

        // Verify that the field was updated correctly
        int actualPort = (int) smtpPortField.get(appender);
        assertEquals("SMTP port should be updated to the value passed to setSmtpPort", newPort, actualPort);
    }
}
