package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSmtpHost_16_STest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected Layout<Object> makeSubjectLayout() {
            return null; // not needed for this test
        }

        @Override
        protected Layout<Object> makeBodyLayout() {
            return null; // not needed for this test
        }

        @Override
        protected EventEvaluator<Object> makeEvaluator() {
            return null; // not needed for this test
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null; // not needed for this test
        }
    }

    @Test
    public void testGetSmtpHost() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default Logback uses "localhost" as the SMTP host
        assertEquals("localhost", appender.getSmtpHost());

        // Change the host and verify the getter reflects the new value
        String customHost = "mail.example.com";
        appender.setSmtpHost(customHost);
        assertEquals(customHost, appender.getSmtpHost());
    }
}
