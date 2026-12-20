package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getFrom_9_SDTest {

    /**
     * Minimal concrete implementation of the abstract {@link SMTPAppenderBase}
     * to allow instantiation for testing the {@code getFrom()} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op for test
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, Object eventObject) {
            // No‑op for test
        }

        // -----------------------------------------------------------------
        // The abstract factory methods required by SMTPAppenderBase.
        // They are not needed for this test, so we simply return null.
        // -----------------------------------------------------------------
        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }

        @Override
        protected PatternLayoutBase<Object> makeNewSubjectPatternLayout(String pattern) {
            return null;
        }

        @Override
        protected PatternLayoutBase<Object> makeNewBodyPatternLayout(String pattern) {
            return null;
        }
    }

    @Test
    public void testGetFrom() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the "from" field should be null
        assertNull("Default from address should be null", appender.getFrom());

        // After setting a value, getFrom() must return the same value
        String expectedFrom = "sender@example.com";
        appender.setFrom(expectedFrom);
        assertEquals("getFrom() should return the value set via setFrom()", expectedFrom, appender.getFrom());
    }
}
