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

            // The abstract method that must be implemented for the test to compile.
            @Override
            protected Layout<Object> makeNewToPatternLayout(String toPattern) {
                // For the purpose of this test we do not need a real Layout implementation.
                return null;
            }
        };

        String expectedFrom = "sender@example.com";
        appender.setFrom(expectedFrom);

        assertEquals(
                "The getFrom() method should return the value set via setFrom()",
                expectedFrom,
                appender.getFrom()
        );
    }
}
