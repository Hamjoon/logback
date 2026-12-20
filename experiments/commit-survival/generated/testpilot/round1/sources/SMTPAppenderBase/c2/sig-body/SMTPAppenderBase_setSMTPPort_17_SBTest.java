package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setSMTPPort(int)}.
 */
public class SMTPAppenderBase_setSMTPPort_17_SBTest {

    @Test
    public void testSetSMTPPort() throws Exception {
        // Create a minimal concrete instance of the abstract class.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected String makeSubject(Object eventObject) {
                return "subject";
            }

            @Override
            protected String makeBody(Object eventObject) {
                return "body";
            }

            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // no‑op for testing
            }
        };

        // Choose a non‑default SMTP port and set it.
        int expectedPort = 2525;
        appender.setSMTPPort(expectedPort);

        // Verify that the protected field smtpPort was updated.
        Field smtpPortField = SMTPAppenderBase.class.getDeclaredField("smtpPort");
        smtpPortField.setAccessible(true);
        int actualPort = (int) smtpPortField.get(appender);

        assertEquals("SMTP port should be updated by setSMTPPort()", expectedPort, actualPort);
    }
}
