package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getCharsetEncoding_40_STest {

    // Minimal concrete subclass of SMTPAppenderBase to allow instantiation.
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op for testing
        }

        @Override
        protected String makeSubject(Object eventObject) {
            return "test-subject";
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            // Not needed for this test – return null.
            return null;
        }
    }

    @Test
    public void testGetCharsetEncoding() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the charsetEncoding field is null.
        assertNull("Default charsetEncoding should be null", appender.getCharsetEncoding());

        // Set a specific charset and verify the getter returns it.
        String charset = "UTF-8";
        appender.setCharsetEncoding(charset);
        assertEquals("Getter should return the charset set via setter", charset, appender.getCharsetEncoding());

        // Reset to null and verify the getter reflects the change.
        appender.setCharsetEncoding(null);
        assertNull("Getter should return null after resetting charsetEncoding to null", appender.getCharsetEncoding());
    }
}
