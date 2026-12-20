package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSubject_10_SDTest {

    @Test
    public void testGetSubject() {
        // Create a minimal concrete implementation of the abstract SMTPAppenderBase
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
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Minimal implementation required to satisfy the abstract contract.
                // The returned layout is not used in this test, so returning null is sufficient.
                return null;
            }
        };

        // Verify the default value is null
        assertNull("Subject should be null before it is set", appender.getSubject());

        // Set a subject and verify that getSubject returns the same value
        String expectedSubject = "Test Subject";
        appender.setSubject(expectedSubject);
        assertEquals("Subject should be the value that was set", expectedSubject, appender.getSubject());
    }
}
