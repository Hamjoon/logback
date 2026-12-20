package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getSMTPHost_15_STest {

    // Minimal concrete implementation of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            // Attach the same context as the appender (if any) to avoid NPEs during start()
            if (getContext() != null) {
                layout.setContext(getContext());
            }
            layout.start();
            return layout;
        }
    }

    @Test
    public void testGetSMTPHost() {
        // 1. Verify default host when none is configured
        TestSMTPAppender defaultAppender = new TestSMTPAppender();
        // The default should be CoreConstants.DEFAULT_HOST ("localhost")
        assertEquals(CoreConstants.DEFAULT_HOST, defaultAppender.getSMTPHost());

        // 2. Verify that a configured host is returned correctly
        TestSMTPAppender customAppender = new TestSMTPAppender();
        String customHost = "mail.example.com";
        customAppender.setSMTPHost(customHost);
        assertEquals(customHost, customAppender.getSMTPHost());
    }
}
