package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.pattern.PatternLayoutBase;

/**
 * Test that verifies the SMTP port getter/setter behaviour of {@link SMTPAppenderBase}.
 * The anonymous subclass provides dummy implementations for the other abstract
 * methods required by {@code SMTPAppenderBase}.
 */
public class SMTPAppenderBase_setSMTPPort_17_SBDTest {

    @Test
    public void testSetSMTPPort() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected String makeSubject(Object event) {
                // Simple deterministic subject for testing purposes
                return "test-subject";
            }

            @Override
            protected PatternLayoutBase<Object> makeNewToPatternLayout(String pattern) {
                // Not needed for this test – return null
                return null;
            }

            @Override
            protected PatternLayoutBase<Object> makeNewFromPatternLayout(String pattern) {
                // Not needed for this test – return null
                return null;
            }
        };

        // Verify the default port (logback defaults to 25)
        assertEquals(25, appender.getSmtpPort());

        // Set a custom SMTP port and verify that the setter works via the getter
        int customPort = 587;
        appender.setSMTPPort(customPort);
        assertEquals(customPort, appender.getSmtpPort());

        // Also verify that calling the alias method setSmtpPort directly yields the same result
        int anotherPort = 2525;
        appender.setSmtpPort(anotherPort);
        assertEquals(anotherPort, appender.getSmtpPort());
    }
}
