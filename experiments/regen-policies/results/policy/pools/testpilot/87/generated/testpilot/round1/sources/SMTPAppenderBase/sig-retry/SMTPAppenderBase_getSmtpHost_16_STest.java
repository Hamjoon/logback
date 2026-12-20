package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSmtpHost_16_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise {@code getSmtpHost()} / {@code setSmtpHost(...)}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // For the purpose of this test we do not need a real Layout implementation.
            // Returning {@code null} is sufficient because the test never uses the layout.
            return null;
        }
    }

    @Test
    public void testGetSmtpHost() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default Logback uses "localhost" as the SMTP host.
        assertEquals("localhost", appender.getSmtpHost());

        // Changing the host via the setter should be reflected by the getter.
        String customHost = "mail.example.com";
        appender.setSmtpHost(customHost);
        assertEquals(customHost, appender.getSmtpHost());

        // Setting the host to null should result in a null return value.
        appender.setSmtpHost(null);
        assertNull(appender.getSmtpHost());
    }
}
