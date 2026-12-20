package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setFrom_11_SBTest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        public Layout<Object> getLayout() {
            return null; // not needed for this test
        }

        @Override
        public EventEvaluator<Object> getEvaluator() {
            return null; // not needed for this test
        }

        @Override
        public String getSubject() {
            return "dummy-subject";
        }
    }

    @Test
    public void testSetFrom() {
        DummySMTPAppender appender = new DummySMTPAppender();
        String expectedFrom = "sender@example.com";

        // invoke the method under test
        appender.setFrom(expectedFrom);

        // verify that the internal state was updated
        assertEquals("The from address should be stored correctly", expectedFrom, appender.getFrom());
    }
}
