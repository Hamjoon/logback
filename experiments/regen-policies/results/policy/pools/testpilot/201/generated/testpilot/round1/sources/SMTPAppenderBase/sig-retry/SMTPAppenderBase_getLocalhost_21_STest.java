package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getLocalhost_21_STest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected Layout<Object> makeSubjectLayout() {
            return null; // not needed for this test
        }

        @Override
        protected Layout<Object> makeBodyLayout() {
            return null; // not needed for this test
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null; // not needed for this test
        }
    }

    @Test
    public void testGetLocalhost() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // 1. When no explicit localhost is set, the method should fall back to a non‑null value
        String defaultHost = appender.getLocalhost();
        assertNotNull("Default localhost must not be null", defaultHost);
        assertFalse("Default localhost should not be empty", defaultHost.isEmpty());

        // 2. After setting a custom localhost, getLocalhost() must return the configured value
        String customHost = "my.custom.host";
        appender.setLocalhost(customHost);
        assertEquals("After setting, getLocalhost() should return the custom value",
                     customHost, appender.getLocalhost());
    }
}
