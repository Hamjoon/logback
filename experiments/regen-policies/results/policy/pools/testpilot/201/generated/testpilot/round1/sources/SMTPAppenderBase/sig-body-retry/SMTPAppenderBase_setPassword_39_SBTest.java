package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setPassword_39_SBTest {

    // Minimal concrete implementation of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override public String getSubject() { return null; }

        @Override public String getBody() { return null; }

        @Override public String getFrom() { return null; }

        @Override public String getTo() { return null; }

        @Override public String getCc() { return null; }

        @Override public String getBcc() { return null; }

        @Override public String getSMTPHost() { return null; }

        @Override public int getSMTPPort() { return 0; }

        @Override public String getSMTPProtocol() { return null; }

        @Override public boolean getSSL() { return false; }

        @Override public boolean getSTARTTLS() { return false; }

        @Override public String getUsername() { return null; }

        // The abstract method required by SMTPAppenderBase
        @Override public PatternLayout makeNewToPatternLayout(String pattern) { return null; }
    }

    @Test
    public void testSetPassword() {
        TestSMTPAppender appender = new TestSMTPAppender();
        String expectedPassword = "s3cr3tP@ssw0rd";

        // invoke the method under test
        appender.setPassword(expectedPassword);

        // the password field is protected; the test class is in the same package,
        // so we can access it directly.
        assertEquals("Password should be stored exactly as provided",
                     expectedPassword, appender.password);
    }
}
