package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpHost_14_STest {

    // Minimal concrete implementation of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected Layout<Object> makeSubjectLayout() {
            // Not needed for this test – return null
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Not needed for this test – return null
            return null;
        }
    }

    @Test
    public void testSetSmtpHost() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify that a normal host name is stored correctly
        String host = "mail.example.com";
        appender.setSmtpHost(host);
        assertEquals("The smtpHost should be set to the provided value", host, appender.getSmtpHost());

        // Verify that setting the host to null results in a null value
        appender.setSmtpHost(null);
        assertNull("The smtpHost should be null after setting null", appender.getSmtpHost());
    }
}
