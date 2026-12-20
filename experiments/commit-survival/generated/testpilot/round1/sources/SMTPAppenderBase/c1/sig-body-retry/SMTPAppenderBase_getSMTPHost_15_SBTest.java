package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSMTPHost_15_SBTest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        // Required abstract method from SMTPAppenderBase
        @Override
        public Layout<Object> makeNewToPatternLayout(String pattern) {
            // For the purpose of this test we can safely return null
            return null;
        }

        // The following methods are required by the concrete subclass but are not
        // abstract in SMTPAppenderBase, so we provide simple implementations without
        // the @Override annotation to avoid compilation issues.
        public String getSubject() {
            return null;
        }

        public Layout<Object> getLayout() {
            return null;
        }

        public EventEvaluator<Object> getEvaluator() {
            return null;
        }
    }

    @Test
    public void testGetSMTPHost() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the SMTP host should be null
        assertNull("Default SMTP host should be null", appender.getSMTPHost());

        // Set a host and verify that the getter returns the same value
        String expectedHost = "smtp.example.com";
        appender.setSMTPHost(expectedHost);
        assertEquals("SMTP host getter should return the value set via setter",
                     expectedHost, appender.getSMTPHost());
    }
}
