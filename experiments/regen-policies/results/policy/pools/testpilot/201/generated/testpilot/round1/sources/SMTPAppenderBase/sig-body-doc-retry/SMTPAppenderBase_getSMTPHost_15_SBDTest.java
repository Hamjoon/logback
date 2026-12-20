package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.layout.PatternLayout;

/**
 * Test for {@link SMTPAppenderBase#getSMTPHost()}.
 *
 * The original test failed because {@link SMTPAppenderBase} is abstract and
 * requires an implementation of {@code makeNewToPatternLayout(String)}.
 * This test provides a minimal concrete implementation of that method.
 */
public class SMTPAppenderBase_getSMTPHost_15_SBDTest {

    @Test
    public void testGetSMTPHost() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Very small, functional implementation sufficient for the test.
                PatternLayout layout = new PatternLayout();
                layout.setPattern(pattern);
                // The context is required for the layout to start correctly.
                layout.setContext(getContext());
                layout.start();
                return layout;
            }
        };

        // 1. By default the SMTP host should be null
        assertNull("SMTP host should be null before it is set", appender.getSMTPHost());

        // 2. Setting the host via setSMTPHost should be reflected by getSMTPHost
        String host1 = "smtp.example.com";
        appender.setSMTPHost(host1);
        assertEquals("getSMTPHost should return the value set via setSMTPHost", host1, appender.getSMTPHost());

        // 3. Setting the host via the legacy setSmtpHost should also be reflected
        String host2 = "mail2.example.com";
        appender.setSmtpHost(host2);
        assertEquals("getSMTPHost should return the value set via setSmtpHost", host2, appender.getSMTPHost());
    }
}
