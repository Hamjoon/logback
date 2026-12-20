package ch.qos.logback.core.net;

import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getCharsetEncoding_40_STest {

    @Test
    public void testGetCharsetEncoding() throws Exception {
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

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                PatternLayout pl = new PatternLayout();
                pl.setPattern(pattern);
                return pl;
            }
        };

        // 1. Verify that the internal charsetEncoding field is initially null
        Field charsetField = SMTPAppenderBase.class.getDeclaredField("charsetEncoding");
        charsetField.setAccessible(true);
        assertNull("charsetEncoding field should initially be null", charsetField.get(appender));

        // 2. When charsetEncoding is not set, the default should be UTF‑8
        assertEquals("Default charset should be UTF-8 when not configured",
                "UTF-8", appender.getCharsetEncoding());

        // 3. After setting a custom charset, the getter must return the same value
        String customCharset = "ISO-8859-1";
        appender.setCharsetEncoding(customCharset);
        assertEquals("Getter should return the charset that was set",
                customCharset, appender.getCharsetEncoding());
    }
}
