package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.nio.charset.Charset;

import static org.junit.Assert.*;

public class SyslogAppenderBase_setCharset_19_SBTest {

    /**
     * Concrete subclass of {@link SyslogAppenderBase} that exposes the protected {@code charset}
     * field via a public getter so that the test can verify the effect of {@code setCharset}.
     */
    private static class DummySyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        protected String buildHeader(Object eventObject) {
            // No header needed for this test.
            return "";
        }

        @Override
        protected void append(Object eventObject) {
            // No actual appending required for this test.
        }

        @Override
        protected Severity getSeverityForEvent(Object eventObject) {
            // Return a default severity – the actual value is irrelevant for this test.
            return Severity.INFO;
        }

        public Charset getCharset() {
            return this.charset;
        }
    }

    @Test
    public void testSetCharset() {
        DummySyslogAppender appender = new DummySyslogAppender();

        // Initially the charset should be null (the default state before any configuration).
        assertNull("Charset should be null before being set", appender.getCharset());

        // Set a specific charset and verify that the internal field reflects the change.
        Charset utf8 = Charset.forName("UTF-8");
        appender.setCharset(utf8);
        assertEquals("Charset should be set to UTF-8", utf8, appender.getCharset());

        // Change to a different charset and verify again.
        Charset iso88591 = Charset.forName("ISO-8859-1");
        appender.setCharset(iso88591);
        assertEquals("Charset should be updated to ISO-8859-1", iso88591, appender.getCharset());
    }
}
