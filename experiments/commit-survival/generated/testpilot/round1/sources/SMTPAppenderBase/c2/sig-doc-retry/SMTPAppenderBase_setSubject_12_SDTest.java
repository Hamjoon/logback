package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setSubject(String)}.
 */
public class SMTPAppenderBase_setSubject_12_SDTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} required for testing.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected Layout<Object> makeSubjectLayout() {
            // Return a no‑op layout; it is never used in this test.
            return new Layout<Object>() {
                @Override public String doLayout(Object event) { return null; }
                @Override public void start() {}
                @Override public void stop() {}
                @Override public boolean isStarted() { return true; }
                @Override public String getContentType() { return null; }
                @Override public String getHeader() { return null; }
                @Override public String getFooter() { return null; }
            };
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Return a simple no‑op layout; the pattern is irrelevant for this test.
            return new Layout<Object>() {
                @Override public String doLayout(Object event) { return null; }
                @Override public void start() {}
                @Override public void stop() {}
                @Override public boolean isStarted() { return true; }
                @Override public String getContentType() { return null; }
                @Override public String getHeader() { return null; }
                @Override public String getFooter() { return null; }
            };
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for the subject test.
        }
    }

    @Test
    public void testSetSubject() throws Exception {
        DummySMTPAppender appender = new DummySMTPAppender();

        // Verify that a normal (non‑null) subject is stored correctly.
        String expected = "Test Subject";
        appender.setSubject(expected);

        Field subjectField = SMTPAppenderBase.class.getDeclaredField("subject");
        subjectField.setAccessible(true);
        assertEquals("The subject field should contain the value passed to setSubject",
                     expected, subjectField.get(appender));

        // Verify that setting a null subject clears the field.
        appender.setSubject(null);
        assertNull("The subject field should be null after setSubject(null)",
                   subjectField.get(appender));
    }
}
