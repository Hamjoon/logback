package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setSubject(String)}.
 */
public class SMTPAppenderBase_setSubject_12_SBTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code setSubject} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb, String subject) {
            // No‑op for testing
        }

        @Override
        protected String getSubjectLayout() {
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Return a dummy layout that does nothing.
            return new LayoutBase<Object>() {
                @Override
                public String doLayout(Object event) {
                    return null;
                }
            };
        }
    }

    @Test
    public void testSetSubject() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify that a non‑null subject is stored correctly
        String expected = "Test Subject";
        appender.setSubject(expected);

        Field subjectField = SMTPAppenderBase.class.getDeclaredField("subjectStr");
        subjectField.setAccessible(true);
        Object actual = subjectField.get(appender);
        assertEquals("The subjectStr field should contain the value passed to setSubject",
                     expected, actual);

        // Verify that setting a null subject clears the field
        appender.setSubject(null);
        assertNull("The subjectStr field should be null after setting a null subject",
                   subjectField.get(appender));
    }
}
