package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSMTPPort_19_STest {

    @Test
    public void testGetSMTPPort() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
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
                // Not needed for this test; returning null is sufficient.
                return null;
            }
        };

        // By default the SMTP port should be 25 (the standard default in Logback)
        assertEquals("Default SMTP port should be 25", 25, appender.getSMTPPort());

        // Change the port and verify the getter reflects the new value
        int customPort = 587;
        appender.setSMTPPort(customPort);
        assertEquals("SMTP port should reflect the value set via setSMTPPort()", customPort, appender.getSMTPPort());
    }
}
