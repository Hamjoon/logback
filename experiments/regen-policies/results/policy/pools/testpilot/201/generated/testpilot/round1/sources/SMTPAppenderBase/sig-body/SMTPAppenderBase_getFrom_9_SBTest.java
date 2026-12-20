package ch.qos.logback.core.net;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getFrom_9_SBTest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<ILoggingEvent> {
        @Override
        protected Layout<ILoggingEvent> makeSubjectLayout() {
            return null;
        }

        @Override
        protected Layout<ILoggingEvent> makeBodyLayout() {
            return null;
        }

        @Override
        protected EventEvaluator<ILoggingEvent> makeEvaluator() {
            return null;
        }
    }

    @Test
    public void testGetFrom() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the 'from' field should be null
        assertNull("Default from address should be null", appender.getFrom());

        // Set a value and verify that getFrom returns it
        String expectedFrom = "sender@example.org";
        appender.setFrom(expectedFrom);
        assertEquals("getFrom should return the value set via setFrom", expectedFrom, appender.getFrom());
    }
}
