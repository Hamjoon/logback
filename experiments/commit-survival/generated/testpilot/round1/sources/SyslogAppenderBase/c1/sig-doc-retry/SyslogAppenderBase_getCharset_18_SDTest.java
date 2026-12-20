package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getCharset_18_SDTest {

    // Minimal concrete subclass to instantiate the abstract SyslogAppenderBase
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        protected String buildHeader(Object event) {
            // Header is irrelevant for this test
            return "";
        }

        @Override
        protected Severity getSeverityForEvent(Object event) {
            // For the purpose of this test any severity is fine.
            // INFO is a reasonable default.
            return Severity.INFO;
        }
    }

    @Test
    public void testGetCharset() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // Default charset should be UTF‑8
        Charset defaultCharset = appender.getCharset();
        assertNotNull("Default charset must not be null", defaultCharset);
        assertEquals("Default charset should be UTF-8",
                StandardCharsets.UTF_8, defaultCharset);

        // Change charset via the public setter and verify the getter reflects the change
        appender.setCharset(Charset.forName("ISO-8859-1"));
        Charset isoCharset = appender.getCharset();
        assertEquals("Charset should be changed to ISO-8859-1",
                Charset.forName("ISO-8859-1"), isoCharset);
    }
}
