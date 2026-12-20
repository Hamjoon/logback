package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSMTPPort_19_SDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} required for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public Layout<Object> getSubjectLayout() {
            return null;
        }

        @Override
        public EventEvaluator<Object> getEvaluator() {
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Stub implementation – pattern handling is not needed for this test.
            return null;
        }
    }

    @Test
    public void testGetSMTPPort() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify the default SMTP port (as defined in SMTPAppenderBase) is 25
        assertEquals("Default SMTP port should be 25", 25, appender.getSMTPPort());

        // Change the port and verify the getter reflects the new value
        int customPort = 587;
        appender.setSMTPPort(customPort);
        assertEquals("SMTP port should reflect the value set via setSMTPPort", customPort, appender.getSMTPPort());
    }
}
