package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getCharsetEncoding_40_SBTest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase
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
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Not needed for charsetEncoding test; return null
            return null;
        }
    }

    @Test
    public void testGetCharsetEncoding() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the charsetEncoding field should be null
        assertNull("Default charsetEncoding should be null", appender.getCharsetEncoding());

        // After setting a value, getCharsetEncoding should return the same value
        String expected = "UTF-8";
        appender.setCharsetEncoding(expected);
        assertEquals("charsetEncoding should match the value set via setCharsetEncoding",
                expected, appender.getCharsetEncoding());

        // Setting it back to null should be reflected as well
        appender.setCharsetEncoding(null);
        assertNull("charsetEncoding should be null after being set to null", appender.getCharsetEncoding());
    }
}
