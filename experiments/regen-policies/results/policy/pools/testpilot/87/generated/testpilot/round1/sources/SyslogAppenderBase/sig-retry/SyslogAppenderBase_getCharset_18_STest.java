package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.nio.charset.Charset;

import static org.junit.Assert.*;

public class SyslogAppenderBase_getCharset_18_STest {

    @Test
    public void testGetCharset() {
        // Create a concrete instance of the abstract SyslogAppenderBase
        SyslogAppenderBase<String> appender = new SyslogAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op for testing
            }

            @Override
            protected Severity getSeverityForEvent(String eventObject) {
                // Return a default severity – the actual value is irrelevant for this test
                return Severity.INFO;
            }
        };

        // By default no charset is configured → should be null
        assertNull("Charset should be null before any configuration", appender.getCharset());

        // Configure a known charset
        String charsetName = "UTF-8";
        appender.setCharset(Charset.forName(charsetName));

        // The getter must now return the Charset instance corresponding to UTF‑8
        Charset expected = Charset.forName(charsetName);
        Charset actual = appender.getCharset();

        assertNotNull("Charset should not be null after setting a value", actual);
        assertEquals("Charset returned by getCharset() does not match the one set via setCharset()", expected, actual);
    }
}
