package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getCharsetEncoding_40_SBDTest {

    @Test
    public void testGetCharsetEncoding() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected String getSubject(Object event) {
                return null;
            }

            @Override
            public Layout<Object> getLayout() {
                return null;
            }

            @Override
            protected EventEvaluator<Object> getEvaluator() {
                return null;
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                return null;
            }
        };

        // By default the charset encoding should be null
        assertNull("Default charsetEncoding should be null", appender.getCharsetEncoding());

        // Set a specific charset and verify the getter returns the same value
        String charset = "UTF-8";
        appender.setCharsetEncoding(charset);
        assertEquals("CharsetEncoding should match the value set via setCharsetEncoding",
                charset, appender.getCharsetEncoding());

        // Setting it to an empty string should be reflected as such
        appender.setCharsetEncoding("");
        assertEquals("CharsetEncoding should reflect an empty string when set",
                "", appender.getCharsetEncoding());

        // Reset to null and verify again
        appender.setCharsetEncoding(null);
        assertNull("CharsetEncoding should be null after resetting to null", appender.getCharsetEncoding());
    }
}
