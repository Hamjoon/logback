package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSMTPPort_19_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and test the {@code getSMTPPort()} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override public String getSubject() { return null; }
        @Override public String getFrom() { return null; }
        @Override public String getTo() { return null; }
        @Override public String getCc() { return null; }
        @Override public String getBcc() { return null; }
        @Override public Layout<Object> getLayout() { return null; }
    }

    @Test
    public void testGetSMTPPort() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default Logback uses port 25 for SMTP.
        assertEquals("Default SMTP port should be 25", 25, appender.getSMTPPort());

        // Change the port via the public setter and verify the alias getter reflects it.
        appender.setSmtpPort(587);
        assertEquals("Custom SMTP port should be returned by getSMTPPort()", 587, appender.getSMTPPort());

        // Verify that the original getter (getSmtpPort) is consistent with the alias.
        assertEquals("Alias getter should match the primary getter", appender.getSmtpPort(), appender.getSMTPPort());
    }
}
