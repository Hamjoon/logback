package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_isAsynchronousSending_27_STest {

    @Test
    public void testIsAsynchronousSending() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            // The abstract methods must be implemented with the correct visibility
            @Override
            public String getSubject() {
                return null;
            }

            @Override
            protected String getBody(Object event) {
                return null;
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // a very small, functional implementation – enough for the test
                PatternLayout layout = new PatternLayout();
                layout.setPattern(pattern);
                layout.setContext(getContext());
                layout.start();
                return layout;
            }

            // start/stop are already concrete in AppenderBase, but we keep them no‑ops
            @Override
            public void start() {
                // No‑op for the test
            }

            @Override
            public void stop() {
                // No‑op for the test
            }
        };

        // By default the asynchronous flag should be false
        assertFalse("Default asynchronous sending should be false", appender.isAsynchronousSending());

        // Enable asynchronous sending and verify the getter reflects the change
        appender.setAsynchronousSending(true);
        assertTrue("Asynchronous sending should be true after setting it", appender.isAsynchronousSending());

        // Disable again and verify
        appender.setAsynchronousSending(false);
        assertFalse("Asynchronous sending should be false after resetting it", appender.isAsynchronousSending());
    }
}
