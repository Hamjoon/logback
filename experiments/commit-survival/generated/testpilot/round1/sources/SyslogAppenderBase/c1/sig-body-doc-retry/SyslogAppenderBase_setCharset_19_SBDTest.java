package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.nio.charset.Charset;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SyslogAppenderBase_setCharset_19_SBDTest {

    @Test
    public void testSetCharset() throws Exception {
        // Create a minimal concrete instance of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            public void start() {
                // no‑op for testing
            }

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // Return a dummy severity; the actual value is irrelevant for this test
                return 0;
            }
        };

        // Use reflection to access the private 'charset' field (no public getter in the base class)
        Field charsetField = SyslogAppenderBase.class.getDeclaredField("charset");
        charsetField.setAccessible(true);

        // Initially the charset should be null
        assertNull("Charset should be null before setting", charsetField.get(appender));

        // Set a specific charset
        Charset utf8 = Charset.forName("UTF-8");
        appender.setCharset(utf8);

        // Verify that the charset field now holds the value we set
        assertEquals("Charset should be set to UTF‑8", utf8, charsetField.get(appender));
    }
}
