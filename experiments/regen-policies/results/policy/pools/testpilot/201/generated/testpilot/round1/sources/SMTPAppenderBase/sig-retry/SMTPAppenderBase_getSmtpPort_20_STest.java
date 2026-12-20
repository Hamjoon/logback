package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSmtpPort_20_STest {

    @Test
    public void testGetSmtpPort() {
        // Create a concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected String makeSubject(Object eventObject) {
                return "test-subject";
            }

            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String toPattern) {
                // Return a minimal PatternLayout; the pattern itself is irrelevant for this test
                PatternLayout layout = new PatternLayout();
                layout.setPattern(toPattern);
                return layout;
            }
        };

        // Verify the default SMTP port (Logback defaults to 25)
        assertEquals(25, appender.getSmtpPort());

        // Change the port and verify the getter reflects the new value
        appender.setSmtpPort(2525);
        assertEquals(2525, appender.getSmtpPort());
    }
}
