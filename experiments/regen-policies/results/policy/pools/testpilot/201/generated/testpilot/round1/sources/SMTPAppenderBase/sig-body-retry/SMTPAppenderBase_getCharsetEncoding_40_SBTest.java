package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getCharsetEncoding_40_SBTest {

    @Test
    public void testGetCharsetEncoding() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void fillBuffer(CyclicBuffer<Object> cb, Object eventObject) {
                // No‑op for testing
            }

            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // No‑op for testing
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Minimal implementation sufficient for the test
                PatternLayout layout = new PatternLayout();
                layout.setPattern(pattern);
                // Ensure the layout has a context (inherited from AppenderBase)
                layout.setContext(getContext());
                layout.start();
                return layout;
            }
        };

        // By default the charsetEncoding field should be null
        assertNull("Default charsetEncoding should be null", appender.getCharsetEncoding());

        // Set a specific charset and verify the getter returns it
        String expectedCharset = "ISO-8859-1";
        appender.setCharsetEncoding(expectedCharset);
        assertEquals("Getter should return the charset set via setter", expectedCharset, appender.getCharsetEncoding());
    }
}
