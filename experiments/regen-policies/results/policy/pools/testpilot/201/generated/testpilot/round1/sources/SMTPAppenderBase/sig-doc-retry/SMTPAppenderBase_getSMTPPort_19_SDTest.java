package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.layout.PatternLayout;

/**
 * Fixed test for {@link SMTPAppenderBase#getSMTPPort()}.
 *
 * The original test failed because {@link SMTPAppenderBase} is abstract and
 * requires implementations for the abstract methods {@code makeNewToPatternLayout}
 * and {@code makeSubjectLayout}.  The anonymous subclass now provides minimal
 * concrete implementations of those methods using {@link PatternLayout}.
 */
public class SMTPAppenderBase_getSMTPPort_19_SDTest {

    @Test
    public void testGetSMTPPort() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                PatternLayout pl = new PatternLayout();
                pl.setPattern(pattern);
                // the context is required for proper initialization
                pl.setContext(getContext());
                pl.start();
                return pl;
            }

            @Override
            protected PatternLayout makeSubjectLayout(String pattern) {
                PatternLayout pl = new PatternLayout();
                pl.setPattern(pattern);
                pl.setContext(getContext());
                pl.start();
                return pl;
            }
        };

        // 1. Verify the default SMTP port (logback uses 25 as the default)
        assertEquals("Default SMTP port should be 25", 25, appender.getSMTPPort());

        // 2. Change the port via the setter and verify the getter reflects the change
        int customPort = 587;
        appender.setSMTPPort(customPort);
        assertEquals("Custom SMTP port should be returned by getSMTPPort()", customPort, appender.getSMTPPort());

        // 3. Verify the alias method getSmtpPort returns the same value
        assertEquals("Alias getSmtpPort() must return the same value as getSMTPPort()",
                     appender.getSMTPPort(), appender.getSmtpPort());
    }
}
