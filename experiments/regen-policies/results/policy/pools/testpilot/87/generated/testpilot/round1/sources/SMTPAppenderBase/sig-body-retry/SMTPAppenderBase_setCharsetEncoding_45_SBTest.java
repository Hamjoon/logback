package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import ch.qos.logback.core.Layout;

/**
 * Tests for {@link SMTPAppenderBase#setCharsetEncoding(String)}.
 */
public class SMTPAppenderBase_setCharsetEncoding_45_SBTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it. The generic type parameter is {@code Object} because the
     * actual event type is irrelevant for this test.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for charset tests.
        }

        @Override
        public void start() {
            // No‑op – not needed for charset tests.
        }

        @Override
        public void stop() {
            // No‑op – not needed for charset tests.
        }

        /**
         * The abstract method required by {@link SMTPAppenderBase}. For the purpose
         * of this test the concrete implementation is irrelevant, so we simply
         * return {@code null}.
         */
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }
    }

    @Test
    public void testSetCharsetEncoding() {
        DummySMTPAppender appender = new DummySMTPAppender();

        // Default should be null (no charset set yet)
        assertNull("Initial charsetEncoding should be null", appender.getCharsetEncoding());

        // Set a charset and verify it is stored correctly
        String firstCharset = "UTF-8";
        appender.setCharsetEncoding(firstCharset);
        assertEquals("Charset should be set to the first value", firstCharset, appender.getCharsetEncoding());

        // Change the charset to a different value and verify the update
        String secondCharset = "ISO-8859-1";
        appender.setCharsetEncoding(secondCharset);
        assertEquals("Charset should be updated to the second value", secondCharset, appender.getCharsetEncoding());

        // Setting to null should clear the field
        appender.setCharsetEncoding(null);
        assertNull("Charset should be cleared when set to null", appender.getCharsetEncoding());
    }
}
