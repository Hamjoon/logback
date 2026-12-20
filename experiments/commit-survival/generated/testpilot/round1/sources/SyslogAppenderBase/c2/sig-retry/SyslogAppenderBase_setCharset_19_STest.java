package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setCharset_19_STest {

    // Concrete subclass exposing the protected charset field for verification
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        public void start() { /* no‑op for test */ }

        @Override
        public void stop() { /* no‑op for test */ }

        @Override
        protected void append(Object eventObject) { /* no‑op for test */ }

        // Implement the abstract method required by SyslogAppenderBase
        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a dummy severity; the actual value is irrelevant for this test
            return 0;
        }

        // Helper to read the protected charset field
        Charset getCharsetField() {
            return this.charset;
        }
    }

    @Test
    public void testSetCharset() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // set a non‑null charset and verify it is stored
        Charset utf8 = StandardCharsets.UTF_8;
        appender.setCharset(utf8);
        assertSame("Charset should be set to UTF‑8", utf8, appender.getCharsetField());

        // set another charset and verify the change
        Charset ascii = StandardCharsets.US_ASCII;
        appender.setCharset(ascii);
        assertSame("Charset should be updated to US‑ASCII", ascii, appender.getCharsetField());

        // setting null should clear the charset
        appender.setCharset(null);
        assertNull("Charset should be null after setting null", appender.getCharsetField());
    }
}
