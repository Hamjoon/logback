package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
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
            protected int getSeverityForEvent(Object eventObject) {
                // Return a default severity (e.g., INFO = 6) for testing purposes
                return 6;
            }
        };

        // Verify the initial charset field is null (default state)
        Field charsetField = SyslogAppenderBase.class.getDeclaredField("charset");
        charsetField.setAccessible(true);
        assertNull("Initial charset should be null", charsetField.get(appender));

        // Set a specific charset and verify the internal field is updated
        Charset utf8 = StandardCharsets.UTF_8;
        appender.setCharset(utf8);
        assertEquals("Charset should be set to UTF‑8", utf8, charsetField.get(appender));

        // Set charset to null and verify the field is cleared
        appender.setCharset(null);
        assertNull("Charset should be cleared to null", charsetField.get(appender));
    }
}
