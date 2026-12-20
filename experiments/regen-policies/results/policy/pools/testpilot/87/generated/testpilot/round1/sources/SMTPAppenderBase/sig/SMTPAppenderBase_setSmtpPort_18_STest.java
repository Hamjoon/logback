package ch.qos.logback.core.net;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpPort_18_STest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<ILoggingEvent> {
        @Override
        public String getSubject() {
            return "test-subject";
        }

        @Override
        public Layout<ILoggingEvent> getLayout() {
            // Returning null is acceptable for this test because we never invoke layout‑related logic.
            return null;
        }
    }

    @Test
    public void testSetSmtpPort() throws Exception {
        // Arrange
        TestSMTPAppender appender = new TestSMTPAppender();
        int expectedPort = 587; // a typical SMTP TLS port

        // Act
        appender.setSmtpPort(expectedPort);

        // Use reflection to read the private field that stores the port value
        Field smtpPortField = SMTPAppenderBase.class.getDeclaredField("smtpPort");
        smtpPortField.setAccessible(true);
        int actualPort = (int) smtpPortField.get(appender);

        // Assert
        assertEquals("SMTP port should be set to the value passed to setSmtpPort()", expectedPort, actualPort);
    }
}
