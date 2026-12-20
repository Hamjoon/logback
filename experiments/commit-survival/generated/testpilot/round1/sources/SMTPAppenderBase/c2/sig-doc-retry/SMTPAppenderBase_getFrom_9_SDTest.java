package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getFrom_9_SDTest {

    @Test
    public void testGetFrom() {
        // Create a concrete instance of the abstract SMTPAppenderBase
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the 'from' field should be null
        assertNull("Expected default from to be null", appender.getFrom());

        // Set a value and verify that getFrom() returns it
        String expectedFrom = "sender@example.com";
        appender.setFrom(expectedFrom);
        assertEquals("getFrom() should return the value set via setFrom()", expectedFrom, appender.getFrom());
    }

    /**
     * Minimal concrete implementation of SMTPAppenderBase required for testing.
     * The abstract makeSubjectLayout() and makeNewToPatternLayout(String) methods
     * are stubbed out because they are not relevant for the getFrom() behavior.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected Layout<Object> makeSubjectLayout() {
            return null; // No subject layout needed for this test
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null; // No to‑pattern layout needed for this test
        }
    }
}
