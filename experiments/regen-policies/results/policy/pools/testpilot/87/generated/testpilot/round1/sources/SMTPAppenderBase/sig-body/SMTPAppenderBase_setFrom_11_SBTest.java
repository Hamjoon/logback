package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SMTPAppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setFrom_11_SBTest {

    @Test
    public void testSetFrom() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }

            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // No‑op for testing
            }

            @Override
            protected String makeSubject(Object event) {
                return "test-subject";
            }
        };

        String expectedFrom = "tester@example.com";
        appender.setFrom(expectedFrom);

        // Verify that the internal 'from' field was set correctly via the public getter
        assertEquals(expectedFrom, appender.getFrom());
    }
}
