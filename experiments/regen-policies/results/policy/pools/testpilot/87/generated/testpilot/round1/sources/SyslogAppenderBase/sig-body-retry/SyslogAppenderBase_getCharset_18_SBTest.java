package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.nio.charset.Charset;

import static org.junit.Assert.*;

public class SyslogAppenderBase_getCharset_18_SBTest {

    @Test
    public void testGetCharset() {
        // Create a minimal concrete subclass of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }

            @Override
            protected Severity getSeverityForEvent(Object eventObject) {
                // Return a default severity – the actual value is irrelevant for this test
                return Severity.INFO;
            }
        };

        // By default the charset field is not set, so getCharset() should return null
        assertNull("Charset should be null before any configuration", appender.getCharset());

        // Configure the appender with a known charset
        appender.setCharset(Charset.forName("UTF-8"));

        // After configuration getCharset() must return the corresponding Charset instance
        assertEquals("Charset should match the one set via setCharset()",
                Charset.forName("UTF-8"),
                appender.getCharset());
    }
}
