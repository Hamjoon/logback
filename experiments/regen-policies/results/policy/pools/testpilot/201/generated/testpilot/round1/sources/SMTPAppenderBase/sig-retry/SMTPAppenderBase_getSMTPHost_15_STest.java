package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.LayoutBase;

/**
 * Fixed test for {@link SMTPAppenderBase#getSMTPHost()}.
 *
 * The original test failed because {@code SMTPAppenderBase} is abstract and
 * requires an implementation of {@code makeNewToPatternLayout(String)}.
 * This version provides a minimal concrete implementation using an
 * anonymous {@link LayoutBase} that simply returns the supplied pattern.
 */
public class SMTPAppenderBase_getSMTPHost_15_STest {

    @Test
    public void testGetSMTPHost() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            public String getSubject() {
                return "test-subject";
            }

            @Override
            public String getBody() {
                return "test-body";
            }

            @Override
            public Layout<Object> makeNewToPatternLayout(String pattern) {
                // Very small Layout implementation that just returns the pattern.
                return new LayoutBase<Object>() {
                    @Override
                    public String doLayout(Object event) {
                        return pattern;
                    }
                };
            }
        };

        // Verify the default SMTP host (as defined by Logback) is "localhost"
        assertEquals("localhost", appender.getSMTPHost());

        // Change the SMTP host using the public setter and verify the getter reflects the change
        String customHost = "mail.example.com";
        appender.setSMTPHost(customHost);
        assertEquals(customHost, appender.getSMTPHost());
    }
}
