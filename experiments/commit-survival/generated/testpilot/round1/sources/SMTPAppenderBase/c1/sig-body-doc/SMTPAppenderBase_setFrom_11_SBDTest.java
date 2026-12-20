package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setFrom_11_SBDTest {

    @Test
    public void testSetFrom() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<ILoggingEvent> appender = new SMTPAppenderBase<ILoggingEvent>() {
            @Override
            public Layout<ILoggingEvent> getLayout() {
                return null; // not needed for this test
            }

            @Override
            public void setLayout(Layout<ILoggingEvent> layout) {
                // no‑op
            }

            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }
        };

        // Verify that the default value is null
        assertNull("Initial 'from' value should be null", appender.getFrom());

        // Set a valid e‑mail address and verify it is stored correctly
        String email = "tester@example.com";
        appender.setFrom(email);
        assertEquals("The 'from' field should be set to the supplied e‑mail address", email, appender.getFrom());

        // Setting the field to null should clear the value
        appender.setFrom(null);
        assertNull("The 'from' field should be null after setting null", appender.getFrom());
    }
}
