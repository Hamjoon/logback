package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.nio.charset.Charset;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SyslogAppenderBase_setCharset_19_STest {

    @Test
    public void testSetCharset() throws Exception {
        // Create a minimal concrete instance of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // Return a dummy severity; the actual value is irrelevant for this test
                return 0;
            }
        };

        // 1. Set a non‑null charset and verify the internal field is updated
        Charset utf8 = Charset.forName("UTF-8");
        appender.setCharset(utf8);

        Field charsetField = SyslogAppenderBase.class.getDeclaredField("charset");
        charsetField.setAccessible(true);
        Object storedCharset = charsetField.get(appender);
        assertEquals("Charset should be set to UTF‑8", utf8, storedCharset);

        // 2. Set charset to null and verify the field becomes null
        appender.setCharset(null);
        storedCharset = charsetField.get(appender);
        assertNull("Charset should be null after setting null", storedCharset);
    }
}
