package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSubject_12_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} that
     * implements the required abstract method and exposes the private
     * {@code subjectStr} field via reflection.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op – we only need the class to be concrete for the test
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            // a very small, functional implementation sufficient for the test
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            layout.setContext(getContext());
            layout.start();
            return layout;
        }

        /** Returns the value of the private {@code subjectStr} field using reflection. */
        String getSubjectStr() {
            try {
                Field f = SMTPAppenderBase.class.getDeclaredField("subjectStr");
                f.setAccessible(true);
                return (String) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testSetSubject() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // regular (non‑null) subject
        String expected = "Test Subject";
        appender.setSubject(expected);
        assertEquals("Subject should be stored unchanged", expected, appender.getSubjectStr());

        // null subject – the field should simply become null
        appender.setSubject(null);
        assertNull("Subject should be null after setting null", appender.getSubjectStr());
    }
}
