package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setPassword_39_SBTest {

    // Minimal concrete implementation of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override protected String getSubject() { return null; }
        @Override protected String getBody() { return null; }
        @Override protected String getFrom() { return null; }
        @Override protected String getTo() { return null; }
        @Override protected String getCc() { return null; }
        @Override protected String getBcc() { return null; }
        @Override protected String getSMTPHost() { return null; }
        @Override protected int getSMTPPort() { return 0; }
        @Override protected String getSMTPProtocol() { return null; }
        @Override protected boolean getSSL() { return false; }
        @Override protected boolean getSTARTTLS() { return false; }
        @Override protected String getUsername() { return null; }
    }

    @Test
    public void testSetPassword() {
        TestSMTPAppender appender = new TestSMTPAppender();
        String expectedPassword = "s3cr3tP@ssw0rd";

        // invoke the method under test
        appender.setPassword(expectedPassword);

        // the password field is protected; the test class is in the same package,
        // so we can access it directly.
        assertEquals("Password should be stored exactly as provided", expectedPassword, appender.password);
    }
}
