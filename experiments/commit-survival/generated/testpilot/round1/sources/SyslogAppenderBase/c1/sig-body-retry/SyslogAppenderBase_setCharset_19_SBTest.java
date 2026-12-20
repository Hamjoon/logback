package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.Charset;

/**
 * Tests for {@link SyslogAppenderBase#setCharset(Charset)}.
 */
public class SyslogAppenderBase_setCharset_19_SBTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} that
     * exposes the protected {@code charset} field via a getter.
     */
    private static class TestAppender extends SyslogAppenderBase<Object> {

        @Override
        protected String buildHeader(Object eventObject) {
            // Header is irrelevant for this test.
            return "";
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Severity is irrelevant for this test; return a dummy value.
            return 0;
        }

        public Charset getCharset() {
            return this.charset;
        }
    }

    @Test
    public void testSetCharset() {
        TestAppender appender = new TestAppender();

        // Verify default charset is null before any configuration.
        assertNull("Charset should be null before being set", appender.getCharset());

        // Set a specific charset and verify the internal field is updated.
        Charset utf8 = Charset.forName("UTF-8");
        appender.setCharset(utf8);
        assertEquals("Charset should be set to UTF-8", utf8, appender.getCharset());

        // Change to a different charset and verify the change.
        Charset iso = Charset.forName("ISO-8859-1");
        appender.setCharset(iso);
        assertEquals("Charset should be updated to ISO-8859-1", iso, appender.getCharset());
    }
}
