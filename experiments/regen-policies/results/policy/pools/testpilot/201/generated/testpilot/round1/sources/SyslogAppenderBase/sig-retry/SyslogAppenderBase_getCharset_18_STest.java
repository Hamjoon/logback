package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.nio.charset.Charset;

import static org.junit.Assert.*;

public class SyslogAppenderBase_getCharset_18_STest {

    /**
     * Minimal concrete subclass of the abstract {@link SyslogAppenderBase}
     * that provides the required abstract method implementations.
     */
    private static class DummySyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        protected String buildHeader(Object eventObject) {
            // Header is irrelevant for charset tests.
            return null;
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a dummy severity (e.g. INFO = 6) – the actual value is not used in the test.
            return 6;
        }
    }

    @Test
    public void testGetCharset() {
        DummySyslogAppender appender = new DummySyslogAppender();

        // 1. The default charset of a newly created SyslogAppenderBase should be UTF‑8
        //    (as defined by CoreConstants.DEFAULT_CHARSET in Logback).  We use the literal
        //    value to avoid dependence on the constant's name.
        Charset expectedDefault = Charset.forName("UTF-8");
        assertEquals("Default charset should be UTF‑8",
                expectedDefault, appender.getCharset());

        // 2. After explicitly setting a charset, getCharset should return the newly set value.
        String newCharsetName = "US-ASCII";
        Charset newCharset = Charset.forName(newCharsetName);
        appender.setCharset(newCharset);
        assertEquals("Charset after setCharset should match the provided charset",
                newCharset, appender.getCharset());
    }
}
