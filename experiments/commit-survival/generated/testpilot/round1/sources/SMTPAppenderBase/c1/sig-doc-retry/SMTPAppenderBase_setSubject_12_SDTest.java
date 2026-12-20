package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSubject_12_SDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and invoke the {@code setSubject} method.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        // The following three methods are the only abstract members that must be
        // provided by a concrete subclass of {@link SMTPAppenderBase}.
        @Override
        protected EventEvaluator<Object> makeEvaluator() {
            return null;
        }

        @Override
        protected CyclicBufferTracker<Object> makeCyclicBufferTracker() {
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // For the purpose of this test we do not need a real layout, so we
            // simply return {@code null}.
            return null;
        }

        // The base class already provides a no‑op {@code start}/{@code stop},
        // so we do not need to override them for this test.
    }

    /**
     * Verifies that {@link SMTPAppenderBase#setSubject(String)} stores the
     * supplied value in the internal {@code subject} field and that a {@code null}
     * argument clears the field.
     */
    @Test
    public void testSetSubject() throws Exception {
        DummySMTPAppender appender = new DummySMTPAppender();

        // Use reflection to read the private 'subject' field.
        Field subjectField = SMTPAppenderBase.class.getDeclaredField("subject");
        subjectField.setAccessible(true);

        // Initially the subject should be null.
        assertNull("Subject should be null before any call to setSubject()", subjectField.get(appender));

        // Set a non‑null subject and verify it is stored correctly.
        String firstSubject = "Test Subject 1";
        appender.setSubject(firstSubject);
        assertEquals("Subject should match the value set via setSubject()", firstSubject,
                subjectField.get(appender));

        // Set another non‑null subject to ensure the field can be overwritten.
        String secondSubject = "Another Subject";
        appender.setSubject(secondSubject);
        assertEquals("Subject should be overwritten by subsequent setSubject() call", secondSubject,
                subjectField.get(appender));

        // Setting the subject to null should clear the field.
        appender.setSubject(null);
        assertNull("Subject should be null after setting it to null", subjectField.get(appender));
    }
}
