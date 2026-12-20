package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayout;

/**
 * Fixed test for {@link SMTPAppenderBase#getSmtpHost()}.
 * The concrete {@code TestSMTPAppender} now implements the missing
 * {@code makeNewToPatternLayout(String)} abstract method.
 */
public class SMTPAppenderBase_getSmtpHost_16_SDTest {

    /**
     * Minimal concrete implementation of the abstract {@link SMTPAppenderBase}
     * so that we can instantiate it in the test.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: this test does not need to actually send e‑mails.
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Create a simple PatternLayout that satisfies the abstract contract.
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            // The layout needs a context; use the appender's context.
            layout.setContext(getContext());
            layout.start();
            return layout;
        }
    }

    @Test
    public void testGetSmtpHost() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the SMTP host should be null (no value configured).
        assertNull("Default SMTP host should be null", appender.getSmtpHost());

        // After setting a host, the getter must return the same value.
        String expectedHost = "mail.example.com";
        appender.setSmtpHost(expectedHost);
        assertEquals("Getter should return the value set via setter", expectedHost, appender.getSmtpHost());
    }
}
