package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSMTPPort_17_STest {

    @Test
    public void testSetSMTPPort() throws Exception {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op
            }

            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }

            // The abstract methods required by SMTPAppenderBase
            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // For the purpose of this test a null layout is sufficient
                return null;
            }

            @Override
            protected Layout<Object> makeSubjectLayout(String pattern) {
                // For the purpose of this test a null layout is sufficient
                return null;
            }
        };

        // Verify the default port (implementation dependent, usually 25)
        Field portField = SMTPAppenderBase.class.getDeclaredField("smtpPort");
        portField.setAccessible(true);
        int defaultPort = (int) portField.get(appender);
        // The default may be 0 if not initialized; we only assert that we can read it
        assertTrue("Default SMTP port should be non‑negative", defaultPort >= 0);

        // Set a new SMTP port and verify the internal state changes accordingly
        int newPort = 587;
        appender.setSMTPPort(newPort);
        int actualPort = (int) portField.get(appender);
        assertEquals("SMTP port should be updated by setSMTPPort()", newPort, actualPort);
    }
}
