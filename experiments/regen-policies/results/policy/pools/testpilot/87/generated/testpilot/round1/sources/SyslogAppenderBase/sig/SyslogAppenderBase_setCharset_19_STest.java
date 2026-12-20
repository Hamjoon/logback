package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link SyslogAppenderBase#setCharset(Charset)}.
 */
public class SyslogAppenderBase_setCharset_19_STest {

    /**
     * A minimal concrete implementation of {@link SyslogAppenderBase} required for testing.
     */
    private static class DummySyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 514;
        }

        @Override
        public String getFacility() {
            return "USER";
        }

        @Override
        public String getSuffixPattern() {
            return "";
        }

        // The abstract methods from AppenderBase are already satisfied by the default
        // implementations (e.g., start/stop) so no further overrides are needed.
    }

    @Test
    public void testSetCharset() throws Exception {
        DummySyslogAppender appender = new DummySyslogAppender();

        // Choose a charset that is different from the default on most platforms.
        Charset expected = StandardCharsets.UTF_8;

        // Invoke the method under test.
        appender.setCharset(expected);

        // Verify that the protected 'charset' field now holds the expected value.
        Field charsetField = SyslogAppenderBase.class.getDeclaredField("charset");
        charsetField.setAccessible(true);
        Charset actual = (Charset) charsetField.get(appender);

        assertEquals("The charset should be set to the value passed to setCharset()", expected, actual);
    }
}
