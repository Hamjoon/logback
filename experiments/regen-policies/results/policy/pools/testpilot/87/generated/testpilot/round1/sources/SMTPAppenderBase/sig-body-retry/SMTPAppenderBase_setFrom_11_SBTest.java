package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setFrom_11_SBTest {

    @Test
    public void testSetFrom() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected String makeSubject(Object event) {
                return "test-subject";
            }

            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // No‑op for testing
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String toPattern) {
                // Minimal PatternLayout implementation sufficient for the test
                PatternLayout layout = new PatternLayout();
                layout.setPattern(toPattern);
                layout.setContext(getContext());
                layout.start();
                return layout;
            }
        };

        String expectedFrom = "tester@example.com";
        appender.setFrom(expectedFrom);

        // Verify that the internal 'from' field was set correctly via the public getter
        assertEquals(expectedFrom, appender.getFrom());
    }
}
