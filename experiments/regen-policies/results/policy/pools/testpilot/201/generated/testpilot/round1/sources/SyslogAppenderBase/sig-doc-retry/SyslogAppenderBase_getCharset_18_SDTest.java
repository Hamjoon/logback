package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.nio.charset.Charset;

import static org.junit.Assert.*;

public class SyslogAppenderBase_getCharset_18_SDTest {

    @Test
    public void testGetCharset() {
        // Create a minimal concrete instance of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected String buildHeader(Object eventObject) {
                // Header is irrelevant for this test
                return "";
            }

            @Override
            protected void append(Object eventObject) {
                // No‑op: we are only interested in charset handling
            }

            @Override
            protected Severity getSeverityForEvent(Object eventObject) {
                // Return a default severity; the actual value is not relevant for this test
                return Severity.INFO;
            }
        };

        // 1. Verify the default charset (should be UTF‑8 according to Logback implementation)
        Charset defaultCharset = Charset.forName("UTF-8");
        assertEquals("Default charset should be UTF-8", defaultCharset, appender.getCharset());

        // 2. Set a different charset and verify that getCharset reflects the change
        String newCharsetName = "ISO-8859-1";
        appender.setCharset(Charset.forName(newCharsetName));
        Charset expected = Charset.forName(newCharsetName);
        assertEquals("Charset should be updated to ISO-8859-1", expected, appender.getCharset());
    }
}
