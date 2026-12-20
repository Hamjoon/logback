package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpPort_18_SDTest {

    @Test
    public void testSetSmtpPort() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            public String getSubject() {
                return "test-subject";
            }

            @Override
            public String getFrom() {
                return "from@example.com";
            }

            @Override
            public String getTo() {
                return "to@example.com";
            }

            @Override
            public EventEvaluator<Object> getEvaluator() {
                return null; // not needed for this test
            }

            @Override
            public Layout<Object> getLayout() {
                return null; // not needed for this test
            }
        };

        // Verify the default SMTP port (as defined in SMTPAppenderBase) is 25
        assertEquals("Default SMTP port should be 25", 25, appender.getSmtpPort());

        // Change the SMTP port using the setter
        int newPort = 587;
        appender.setSmtpPort(newPort);

        // Verify that the getter now returns the newly set value
        assertEquals("SMTP port should be updated to the value set via setSmtpPort", newPort, appender.getSmtpPort());
    }
}
