package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.nio.charset.Charset;

import static org.junit.Assert.*;

public class SyslogAppenderBase_getCharset_18_STest {

    // Minimal concrete implementation of the abstract SyslogAppenderBase
    private static class DummySyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        protected String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 514;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a default severity (INFO = 6)
            return 6;
        }
    }

    @Test
    public void testGetCharset() {
        DummySyslogAppender appender = new DummySyslogAppender();

        // By default the charset should be UTF‑8 as defined in CoreConstants
        Charset defaultCharset = appender.getCharset();
        assertNotNull("Default charset should not be null", defaultCharset);
        assertEquals("Default charset should be UTF-8",
                CoreConstants.UTF_8_CHARSET, defaultCharset);

        // Change the charset via the public setter and verify the getter reflects it
        String newCharsetName = "US-ASCII";
        Charset newCharset = Charset.forName(newCharsetName);
        appender.setCharset(newCharset);
        assertEquals("Charset after setCharset should match the supplied value",
                newCharset, appender.getCharset());
    }
}
