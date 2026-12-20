package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setFrom_11_SBTest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Not needed for this test – return null
            return null;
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
