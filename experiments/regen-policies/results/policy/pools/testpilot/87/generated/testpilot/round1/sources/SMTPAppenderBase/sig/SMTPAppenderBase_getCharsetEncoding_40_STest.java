package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getCharsetEncoding_40_STest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase to allow instantiation.
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public void setLayout(Layout<Object> layout) {
            // no‑op for test
        }

        @Override
        public Layout<Object> getSubjectLayout() {
            return null;
        }

        @Override
        public void setSubjectLayout(Layout<Object> layout) {
            // no‑op for test
        }
    }

    @Test
    public void testGetCharsetEncoding() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the charset encoding should be null (i.e., platform default).
        assertNull("Default charsetEncoding should be null", appender.getCharsetEncoding());

        // After setting a non‑null charset, the getter must return the same value.
        String charset = "UTF-8";
        appender.setCharsetEncoding(charset);
        assertEquals("Getter should return the charset set via setter", charset, appender.getCharsetEncoding());

        // Setting the charset back to null should be reflected by the getter.
        appender.setCharsetEncoding(null);
        assertNull("Getter should return null after resetting charsetEncoding to null", appender.getCharsetEncoding());
    }
}
