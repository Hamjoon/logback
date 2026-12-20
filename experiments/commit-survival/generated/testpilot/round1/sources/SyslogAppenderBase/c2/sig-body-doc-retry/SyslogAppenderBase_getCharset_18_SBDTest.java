package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.Charset;

/**
 * Tests for {@link SyslogAppenderBase#getCharset()}.
 */
public class SyslogAppenderBase_getCharset_18_SBDTest {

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

        // Verify the default charset (Logback defaults to UTF‑8)
        Charset expectedDefault = Charset.forName("UTF-8");
        assertEquals("Default charset should be UTF-8", expectedDefault, appender.getCharset());

        // Change the charset via the public setter and verify the change
        Charset isoCharset = Charset.forName("ISO-8859-1");
        appender.setCharset(isoCharset);
        assertEquals("Charset should reflect the value set via setCharset()", isoCharset, appender.getCharset());
    }
}
