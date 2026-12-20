package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.Charset;

/**
 * Tests for {@link SyslogAppenderBase#getCharset()}.
 */
public class SyslogAppenderBase_getCharset_18_SBTest {

    @Test
    public void testGetCharset() {
        // Create a minimal concrete instance of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op: we only need the instance to test getCharset()
            }

            @Override
            protected Severity getSeverityForEvent(Object eventObject) {
                // Return any valid severity; INFO is sufficient for the test
                return Severity.INFO;
            }
        };

        // 1. Verify the default state – the charset field should be null
        assertNull("Charset should be null before any configuration", appender.getCharset());

        // 2. Configure a known charset via the public setter
        appender.setCharset(Charset.forName("UTF-8"));

        // 3. Retrieve the charset and verify it matches the expected value
        Charset expected = Charset.forName("UTF-8");
        assertEquals("Charset should reflect the value set via setCharset()", expected, appender.getCharset());
    }
}
