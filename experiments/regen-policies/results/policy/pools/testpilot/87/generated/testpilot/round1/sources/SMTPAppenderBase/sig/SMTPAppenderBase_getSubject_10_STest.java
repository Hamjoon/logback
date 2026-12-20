package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSubject_10_STest {

    @Test
    public void testGetSubject() {
        // Create a minimal concrete implementation of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected void start() {
                // no‑op for testing
            }

            @Override
            protected void stop() {
                // no‑op for testing
            }

            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // no‑op for testing
            }
        };

        // Before any configuration the subject should be null
        assertNull("Subject should be null before it is set", appender.getSubject());

        // Set a subject and verify that getSubject returns the same value
        String expectedSubject = "Test Email Subject";
        appender.setSubject(expectedSubject);
        assertEquals("getSubject should return the value set via setSubject",
                     expectedSubject, appender.getSubject());
    }
}
