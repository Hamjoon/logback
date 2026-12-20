package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getFrom_9_SBTest {

    @Test
    public void testGetFrom() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            public Layout<Object> getLayout() {
                return null;
            }

            @Override
            public void setLayout(Layout<Object> layout) {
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

        String expectedFrom = "sender@example.com";
        appender.setFrom(expectedFrom);

        assertEquals("The getFrom() method should return the value set via setFrom()", 
                     expectedFrom, appender.getFrom());
    }
}
