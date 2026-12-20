package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.nio.charset.Charset;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setCharset_19_SDTest {

    // Minimal concrete implementation of the abstract SyslogAppenderBase
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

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
            return "LOCAL0";
        }

        // The abstract method defined in SyslogAppenderBase that must be implemented.
        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a default severity (e.g., INFO = 6) – the actual value is irrelevant for this test.
            return 6;
        }

        // getSuffixPattern is not abstract in SyslogAppenderBase; we provide a concrete implementation
        // without the @Override annotation to avoid compilation issues if the method does not exist.
        public String getSuffixPattern() {
            return null;
        }
    }

    @Test
    public void testSetCharset() {
        TestSyslogAppender appender = new TestSyslogAppender();

        Charset expected = Charset.forName("UTF-16");
        appender.setCharset(expected);

        try {
            Field charsetField = SyslogAppenderBase.class.getDeclaredField("charset");
            charsetField.setAccessible(true);
            Charset actual = (Charset) charsetField.get(appender);
            assertEquals("Charset should be set to the value passed to setCharset()", expected, actual);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access charset field via reflection: " + e);
        }
    }
}
