package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getCharsetEncoding_40_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code getCharsetEncoding()} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected Layout<Object> makeSubjectLayout() {
            return null; // not needed for this test
        }

        @Override
        protected Layout<Object> makeBodyLayout() {
            return null; // not needed for this test
        }

        @Override
        protected EventEvaluator<Object> makeEvaluator() {
            return null; // not needed for this test
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null; // not needed for this test
        }

        // No need to override start() / stop() because they are final in AppenderBase.
    }

    @Test
    public void testGetCharsetEncoding() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the charsetEncoding field should be null.
        assertNull("Default charsetEncoding should be null", appender.getCharsetEncoding());

        // After setting a value, the getter must return the same value.
        String expected = "UTF-8";
        appender.setCharsetEncoding(expected);
        assertEquals("Getter should return the value set via setter", expected, appender.getCharsetEncoding());

        // Changing the value again should be reflected.
        String another = "ISO-8859-1";
        appender.setCharsetEncoding(another);
        assertEquals("Getter should reflect the most recent value set", another, appender.getCharsetEncoding());
    }
}
