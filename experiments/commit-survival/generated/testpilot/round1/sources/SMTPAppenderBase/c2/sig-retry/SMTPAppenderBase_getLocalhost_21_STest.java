package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getLocalhost_21_STest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase for testing purposes.
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected Layout<Object> makeSubjectLayout() {
            // Subject layout is not needed for this test.
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Pattern layout is not needed for this test.
            return null;
        }
    }

    @Test
    public void testGetLocalhost() {
        // Create an instance of the concrete test appender.
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify that the default value is non‑null (it should fall back to the machine's host name or "localhost").
        String defaultHost = appender.getLocalhost();
        assertNotNull("Default localhost should not be null", defaultHost);
        assertFalse("Default localhost should not be empty", defaultHost.isEmpty());

        // Set a custom localhost value and verify that the getter returns the value that was set.
        String customHost = "my.custom.host";
        appender.setLocalhost(customHost);
        assertEquals("Getter should return the value set via setLocalhost()", customHost, appender.getLocalhost());
    }
}
