package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getFrom_9_STest {

    // Minimal concrete implementation of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String toPattern) {
            // For the purpose of this test a null layout is sufficient.
            return null;
        }
    }

    @Test
    public void testGetFrom() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the 'from' property should be null
        assertNull("Default from address should be null", appender.getFrom());

        // Set a valid from address and verify it is returned
        String fromAddress = "tester@example.com";
        appender.setFrom(fromAddress);
        assertEquals("Getter should return the value set via setter", fromAddress, appender.getFrom());

        // Reset to null and verify the getter reflects the change
        appender.setFrom(null);
        assertNull("Getter should return null after resetting the value", appender.getFrom());
    }
}
