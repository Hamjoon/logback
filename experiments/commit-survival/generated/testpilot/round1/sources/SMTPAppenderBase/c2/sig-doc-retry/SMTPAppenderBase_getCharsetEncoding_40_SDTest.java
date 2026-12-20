package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getCharsetEncoding_40_SDTest {

    @Test
    public void testGetCharsetEncoding() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected String makeSubject(Object eventObject) {
                return "test-subject";
            }

            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // no‑op for testing
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // Return a dummy layout; its behaviour is irrelevant for this test
                return new LayoutBase<Object>() {
                    @Override
                    public String doLayout(Object event) {
                        return null;
                    }
                };
            }
        };

        // By default the charset encoding should be null
        assertNull("Default charsetEncoding should be null", appender.getCharsetEncoding());

        // Set a charset and verify the getter returns the same value
        String expected = "UTF-8";
        appender.setCharsetEncoding(expected);
        assertEquals("Getter should return the charset set via setter", expected, appender.getCharsetEncoding());

        // Setting it back to null should be reflected by the getter
        appender.setCharsetEncoding(null);
        assertNull("Getter should return null after resetting charsetEncoding", appender.getCharsetEncoding());
    }
}
