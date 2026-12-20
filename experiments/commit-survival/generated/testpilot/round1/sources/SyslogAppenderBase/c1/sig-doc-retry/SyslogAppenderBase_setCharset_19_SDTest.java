package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setCharset_19_SDTest {

    /**
     * Minimal concrete implementation of the abstract {@link SyslogAppenderBase}
     * so that we can instantiate it and test the {@code setCharset} method.
     */
    private static class DummySyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing purposes.
        }

        @Override
        protected Severity getSeverityForEvent(Object eventObject) {
            // Return a default severity; the actual value is irrelevant for this test.
            return Severity.INFO;
        }
    }

    @Test
    public void testSetCharset() {
        DummySyslogAppender appender = new DummySyslogAppender();

        // Verify the default charset is not null (Logback defaults to UTF‑8)
        assertNotNull("Default charset should be non‑null", appender.getCharset());

        // Change the charset to US‑ASCII
        Charset ascii = StandardCharsets.US_ASCII;
        appender.setCharset(ascii);

        // The getter should now return the charset we set
        assertEquals("Charset should be updated to US‑ASCII", ascii, appender.getCharset());

        // Changing to another charset should also be reflected
        Charset iso = StandardCharsets.ISO_8859_1;
        appender.setCharset(iso);
        assertEquals("Charset should be updated to ISO‑8859‑1", iso, appender.getCharset());
    }
}
