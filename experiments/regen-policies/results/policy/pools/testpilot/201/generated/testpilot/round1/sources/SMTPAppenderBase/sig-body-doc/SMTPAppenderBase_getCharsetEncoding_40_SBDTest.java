package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getCharsetEncoding_40_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code getCharsetEncoding()} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public Layout<Object> getLayout() {
            // Not needed for this test
            return null;
        }

        @Override
        public Layout<Object> getSubjectLayout() {
            // Not needed for this test
            return null;
        }

        @Override
        public EventEvaluator<Object> getEvaluator() {
            // Not needed for this test
            return null;
        }

        @Override
        public void start() {
            // No‑op for the test
        }

        @Override
        public void stop() {
            // No‑op for the test
        }
    }

    @Test
    public void testGetCharsetEncoding() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Default value should be null
        assertNull("Default charsetEncoding should be null", appender.getCharsetEncoding());

        // After setting a non‑null value, the getter must return the same value
        String encoding = "UTF-8";
        appender.setCharsetEncoding(encoding);
        assertEquals("Getter should return the value set via setter", encoding, appender.getCharsetEncoding());

        // Setting the value back to null should be reflected by the getter
        appender.setCharsetEncoding(null);
        assertNull("Getter should return null after setting null", appender.getCharsetEncoding());
    }
}
