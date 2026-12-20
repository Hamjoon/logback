package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getCharsetEncoding_40_SDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code getCharsetEncoding()} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: the test does not need to actually log anything.
        }
    }

    @Test
    public void testGetCharsetEncoding() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // 1. By default the charset encoding should be {@code null}.
        assertNull("Default charsetEncoding should be null", appender.getCharsetEncoding());

        // 2. After setting a value, the getter must return exactly that value.
        String expected = "UTF-8";
        appender.setCharsetEncoding(expected);
        assertEquals("Getter should return the charset set via setter", expected,
                appender.getCharsetEncoding());

        // 3. Setting the value back to {@code null} should be reflected by the getter.
        appender.setCharsetEncoding(null);
        assertNull("Getter should return null after setting null", appender.getCharsetEncoding());
    }
}
