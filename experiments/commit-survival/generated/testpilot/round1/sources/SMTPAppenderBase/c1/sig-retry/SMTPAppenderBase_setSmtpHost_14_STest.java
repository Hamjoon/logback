package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpHost_14_STest {

    @Test
    public void testSetSmtpHost() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            public String getSubject() {
                return "test-subject";
            }

            @Override
            public Layout<Object> getLayout() {
                // Layout is not needed for this test; return null.
                return null;
            }

            @Override
            public EventEvaluator<Object> getEvaluator() {
                // Evaluator is not needed for this test; return null.
                return null;
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // Not needed for this test; return null.
                return null;
            }
        };

        // Verify default value is null
        assertNull("Initial smtpHost should be null", appender.getSmtpHost());

        // Set a non‑null host and verify it is stored correctly
        String host = "mail.example.com";
        appender.setSmtpHost(host);
        assertEquals("smtpHost should be set to the provided value", host, appender.getSmtpHost());

        // Set the host to null and verify the field is cleared
        appender.setSmtpHost(null);
        assertNull("smtpHost should be null after setting null", appender.getSmtpHost());
    }
}
