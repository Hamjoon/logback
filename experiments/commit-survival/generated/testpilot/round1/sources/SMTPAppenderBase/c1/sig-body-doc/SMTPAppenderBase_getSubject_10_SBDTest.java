package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSubject_10_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code getSubject()} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need the object for testing getters/setters.
        }
    }

    @Test
    public void testGetSubject() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // 1. By default the subject should be {@code null}.
        assertNull("Default subject should be null", appender.getSubject());

        // 2. After setting a subject, {@code getSubject()} must return the same value.
        String firstSubject = "Test Subject";
        appender.setSubject(firstSubject);
        assertEquals("Subject should match the value set first", firstSubject, appender.getSubject());

        // 3. Changing the subject should be reflected by the getter.
        String secondSubject = "Another Subject";
        appender.setSubject(secondSubject);
        assertEquals("Subject should match the value set second", secondSubject, appender.getSubject());
    }
}
