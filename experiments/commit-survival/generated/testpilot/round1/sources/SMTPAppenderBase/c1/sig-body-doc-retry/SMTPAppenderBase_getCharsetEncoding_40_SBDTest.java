package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getCharsetEncoding_40_SBDTest {

    // Minimal concrete implementation of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected Layout<Object> makeSubjectLayout() {
            return null;
        }

        @Override
        protected Layout<Object> makeBodyLayout() {
            return null;
        }

        @Override
        protected EventEvaluator<Object> makeEvaluator() {
            return null;
        }

        // Added to satisfy the abstract contract of SMTPAppenderBase
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // For the purpose of this test the actual layout is irrelevant.
            // Returning null is acceptable because the test does not use it.
            return null;
        }
    }

    @Test
    public void testGetCharsetEncoding() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Default value should be null
        assertNull("Charset encoding should be null before it is set", appender.getCharsetEncoding());

        // Set a charset and verify the getter returns the same value
        String charset = "UTF-8";
        appender.setCharsetEncoding(charset);
        assertEquals("Getter should return the charset that was set", charset, appender.getCharsetEncoding());

        // Reset to null and verify again
        appender.setCharsetEncoding(null);
        assertNull("Getter should return null after resetting the charset", appender.getCharsetEncoding());
    }
}
