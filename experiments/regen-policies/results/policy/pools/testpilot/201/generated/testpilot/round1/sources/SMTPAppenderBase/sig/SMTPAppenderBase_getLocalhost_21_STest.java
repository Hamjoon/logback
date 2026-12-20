package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.util.OptionHelper;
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
    }

    @Test
    public void testGetLocalhost() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // 1. When no explicit localhost is set, the method should fall back to OptionHelper.getLocalHost()
        String fallbackHost = OptionHelper.getLocalHost();
        String actualDefaultHost = appender.getLocalhost();
        assertNotNull("Default localhost must not be null", actualDefaultHost);
        assertEquals("Default localhost should match OptionHelper.getLocalHost()", fallbackHost, actualDefaultHost);

        // 2. After setting a custom localhost, getLocalhost() must return the configured value
        String customHost = "my.custom.host";
        appender.setLocalhost(customHost);
        assertEquals("After setting, getLocalhost() should return the custom value", customHost, appender.getLocalhost());
    }
}
