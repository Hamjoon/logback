package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.nio.charset.Charset;

import static org.junit.Assert.*;

public class SyslogAppenderBase_getCharset_18_SBDTest {

    @Test
    public void testGetCharset() {
        // Create a minimal concrete instance of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected Severity getSeverityForEvent(Object eventObject) {
                // Return a default severity for the purpose of the test
                return Severity.INFO;
            }
        };

        // Verify the default is null (no charset configured yet)
        assertNull("Charset should be null before any configuration", appender.getCharset());

        // Configure the charset using the public setter (accepts a Charset instance)
        appender.setCharset(Charset.forName("UTF-8"));

        // Retrieve the charset and verify it matches the expected value
        Charset charset = appender.getCharset();
        assertNotNull("Charset should not be null after setting it", charset);
        assertEquals("UTF-8", charset.name());
    }
}
