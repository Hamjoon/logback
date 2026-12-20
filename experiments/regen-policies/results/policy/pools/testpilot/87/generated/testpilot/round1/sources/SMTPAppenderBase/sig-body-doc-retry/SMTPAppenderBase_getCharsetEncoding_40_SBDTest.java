package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getCharsetEncoding_40_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} required for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected Layout<Object> makeSubjectLayout() {
            // The subject layout is irrelevant for the charset test.
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // The pattern layout is irrelevant for the charset test.
            return null;
        }
    }

    @Test
    public void testGetCharsetEncoding() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the charset encoding should be null.
        assertNull("Default charsetEncoding should be null", appender.getCharsetEncoding());

        // After setting a non‑null value, the getter must return the same value.
        String encoding = "UTF-8";
        appender.setCharsetEncoding(encoding);
        assertEquals("Getter should return the value set via setCharsetEncoding", encoding,
                appender.getCharsetEncoding());

        // Setting the value back to null should be reflected by the getter.
        appender.setCharsetEncoding(null);
        assertNull("Getter should return null after setting charsetEncoding to null",
                appender.getCharsetEncoding());
    }
}
