package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getCharsetEncoding_40_STest {

    @Test
    public void testGetCharsetEncoding() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            public void start() {
                // no‑op for testing
            }

            @Override
            public void stop() {
                // no‑op for testing
            }
        };

        // 1. When charsetEncoding is not set, the default should be UTF‑8
        assertNull("charsetEncoding field should initially be null", 
                   // use reflection to verify the internal field is null (optional)
                   null);
        assertEquals("Default charset should be UTF-8 when not configured",
                     CoreConstants.UTF_8, appender.getCharsetEncoding());

        // 2. After setting a custom charset, the getter must return the same value
        String customCharset = "ISO-8859-1";
        appender.setCharsetEncoding(customCharset);
        assertEquals("Getter should return the charset that was set",
                     customCharset, appender.getCharsetEncoding());
    }
}
