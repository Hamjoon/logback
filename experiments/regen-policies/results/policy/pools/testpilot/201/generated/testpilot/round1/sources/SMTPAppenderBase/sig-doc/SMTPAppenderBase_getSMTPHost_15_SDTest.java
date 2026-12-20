package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSMTPHost_15_SDTest {

    @Test
    public void testGetSMTPHost() {
        // Create an anonymous concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No-op for testing purposes
            }
        };

        // Verify the default SMTP host (as defined in CoreConstants)
        assertEquals(CoreConstants.DEFAULT_HOST, appender.getSMTPHost());

        // Change the SMTP host and verify that the getter reflects the new value
        String customHost = "mail.example.com";
        appender.setSMTPHost(customHost);
        assertEquals(customHost, appender.getSMTPHost());
    }
}
