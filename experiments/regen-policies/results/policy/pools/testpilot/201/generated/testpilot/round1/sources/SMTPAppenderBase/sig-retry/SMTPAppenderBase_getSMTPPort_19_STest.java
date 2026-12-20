package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSMTPPort_19_STest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase for testing purposes
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected Layout<Object> makeSubjectLayout() {
            // Not needed for this test
            return null;
        }

        @Override
        protected Layout<Object> makeBodyLayout() {
            // Not needed for this test
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Not needed for this test
            return null;
        }
    }

    @Test
    public void testGetSMTPPort() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the SMTP port field is 0 (meaning “not set”)
        assertEquals("Default SMTP port should be 0", 0, appender.getSMTPPort());

        // After setting a specific port, getSMTPPort should return that value
        int expectedPort = 587;
        appender.setSMTPPort(expectedPort);
        assertEquals("SMTP port should reflect the value set via setSMTPPort()", expectedPort,
                appender.getSMTPPort());
    }
}
