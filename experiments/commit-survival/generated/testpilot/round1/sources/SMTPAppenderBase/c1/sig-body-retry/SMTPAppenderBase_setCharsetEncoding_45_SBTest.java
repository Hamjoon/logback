package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setCharsetEncoding_45_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code setCharsetEncoding} method.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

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
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Not needed for this test
            return null;
        }
    }

    @Test
    public void testSetCharsetEncoding() {
        DummySMTPAppender appender = new DummySMTPAppender();

        // By default the charsetEncoding field should be null
        assertNull("Initial charsetEncoding should be null", appender.getCharsetEncoding());

        // Set a specific charset and verify that the getter returns the same value
        String charset = "UTF-8";
        appender.setCharsetEncoding(charset);
        assertEquals("charsetEncoding should be set to the value passed to setCharsetEncoding",
                charset, appender.getCharsetEncoding());

        // Change it to another value and verify again
        String anotherCharset = "ISO-8859-1";
        appender.setCharsetEncoding(anotherCharset);
        assertEquals("charsetEncoding should reflect the most recent value set",
                anotherCharset, appender.getCharsetEncoding());
    }
}
