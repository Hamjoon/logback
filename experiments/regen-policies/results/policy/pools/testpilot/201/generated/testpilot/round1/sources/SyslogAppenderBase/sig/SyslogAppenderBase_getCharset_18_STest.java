package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.nio.charset.Charset;

import static org.junit.Assert.*;

public class SyslogAppenderBase_getCharset_18_STest {

    // Minimal concrete subclass of the abstract SyslogAppenderBase for testing purposes.
    private static class DummySyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected String buildHeader(Object eventObject) {
            // Not needed for charset tests.
            return null;
        }
    }

    @Test
    public void testGetCharset() {
        DummySyslogAppender appender = new DummySyslogAppender();

        // 1. Default charset should be the Logback default (UTF‑8 as defined in CoreConstants).
        Charset defaultCharset = Charset.forName(CoreConstants.DEFAULT_CHARSET);
        assertEquals("Default charset should be CoreConstants.DEFAULT_CHARSET",
                defaultCharset, appender.getCharset());

        // 2. After explicitly setting a charset, getCharset should return the newly set value.
        String newCharsetName = "US-ASCII";
        appender.setCharset(newCharsetName);
        Charset expected = Charset.forName(newCharsetName);
        assertEquals("Charset after setCharset should match the provided charset",
                expected, appender.getCharset());
    }
}
