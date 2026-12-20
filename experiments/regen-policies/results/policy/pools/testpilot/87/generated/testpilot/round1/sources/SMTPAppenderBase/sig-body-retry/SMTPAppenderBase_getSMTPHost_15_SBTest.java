package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSMTPHost_15_SBTest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase for testing purposes.
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public Layout<Object> getLayout() {
            return null; // layout not needed for this test
        }

        @Override
        public EventEvaluator<Object> getEvaluator() {
            return null; // evaluator not needed for this test
        }

        // Required abstract method from SMTPAppenderBase.
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Not needed for this test; return null.
            return null;
        }
    }

    @Test
    public void testGetSMTPHost() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // When no host is configured, the getter should return null.
        assertNull("SMTP host should be null before it is set", appender.getSMTPHost());

        // Set a host and verify that the getter returns the same value.
        String expectedHost = "smtp.example.org";
        appender.setSMTPHost(expectedHost);
        assertEquals("SMTP host should match the value set via setSMTPHost",
                     expectedHost, appender.getSMTPHost());
    }
}
