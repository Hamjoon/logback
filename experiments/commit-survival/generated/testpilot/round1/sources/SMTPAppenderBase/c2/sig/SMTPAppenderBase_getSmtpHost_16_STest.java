package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSmtpHost_16_STest {

    @Test
    public void testGetSmtpHost() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected String getSubject(Object eventObject) {
                return null;
            }

            @Override
            protected String getBody(Object eventObject) {
                return null;
            }
        };

        // When no host is set, the default host defined in CoreConstants should be returned
        assertEquals(CoreConstants.DEFAULT_HOST, appender.getSmtpHost());

        // After explicitly setting a host, the same value should be returned
        String customHost = "mail.example.com";
        appender.setSmtpHost(customHost);
        assertEquals(customHost, appender.getSmtpHost());
    }
}
