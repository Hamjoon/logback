package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSmtpHost_16_STest {

    @Test
    public void testGetSmtpHost() {
        // Create a concrete instance of the abstract SMTPAppenderBase
        TestAppender appender = new TestAppender();

        // Verify the default SMTP host (as defined in CoreConstants)
        // CoreConstants does not expose DEFAULT_SMTP_HOST, the generic default host constant is used instead.
        assertEquals(CoreConstants.DEFAULT_HOST, appender.getSmtpHost());

        // Change the host and verify the getter reflects the new value
        String customHost = "mail.example.com";
        appender.setSmtpHost(customHost);
        assertEquals(customHost, appender.getSmtpHost());
    }

    // Minimal concrete subclass needed for testing the protected functionality
    private static class TestAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need the class to be instantiable for the test
        }

        @Override
        protected LayoutBase<Object> makeNewToPatternLayout(String pattern) {
            // Return a simple Layout that does nothing; sufficient for the abstract contract.
            return new LayoutBase<Object>() {
                @Override
                public String doLayout(Object event) {
                    return "";
                }
            };
        }
    }
}
