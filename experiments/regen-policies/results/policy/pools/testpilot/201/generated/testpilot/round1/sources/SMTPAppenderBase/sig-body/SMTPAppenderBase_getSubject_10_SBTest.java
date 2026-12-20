package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSubject_10_SBTest {

    @Test
    public void testGetSubject() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing purposes
            }
        };

        // 1. By default the subject should be null
        assertNull("Subject should be null before it is set", appender.getSubject());

        // 2. After setting a subject, getSubject must return the same value
        String firstSubject = "Test Subject";
        appender.setSubject(firstSubject);
        assertEquals("Subject should match the value that was set", firstSubject, appender.getSubject());

        // 3. Changing the subject should be reflected by getSubject as well
        String secondSubject = "Another Subject";
        appender.setSubject(secondSubject);
        assertEquals("Subject should reflect the most recent value set", secondSubject, appender.getSubject());
    }
}
