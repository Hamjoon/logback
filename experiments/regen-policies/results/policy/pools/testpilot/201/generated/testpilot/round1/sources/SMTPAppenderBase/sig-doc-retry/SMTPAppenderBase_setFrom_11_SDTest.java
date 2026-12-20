package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setFrom_11_SDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code setFrom(String)} method.
     */
    private static class MinimalSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected Layout<Object> makeSubjectLayout() {
            // No subject layout needed for this test
            return null;
        }

        @Override
        protected Layout<Object> makeBodyLayout() {
            // No body layout needed for this test
            return null;
        }

        @Override
        protected EventEvaluator<Object> makeEvaluator() {
            // No evaluator needed for this test
            return null;
        }

        @Override
        protected PatternLayout<Object> makeNewToPatternLayout(String pattern) {
            // Simple implementation sufficient for instantiation
            PatternLayout<Object> pl = new PatternLayout<>();
            pl.setPattern(pattern);
            return pl;
        }
    }

    @Test
    public void testSetFrom() throws Exception {
        MinimalSMTPAppender appender = new MinimalSMTPAppender();

        // 1. Normal e‑mail address
        String expected = "sender@example.com";
        appender.setFrom(expected);

        // Verify that the private field 'from' now holds the expected value.
        Field fromField = SMTPAppenderBase.class.getDeclaredField("from");
        fromField.setAccessible(true);
        Object actual = fromField.get(appender);
        assertEquals("The 'from' field should contain the value passed to setFrom()", expected, actual);

        // 2. Setting the value to null should store null (no validation is performed in the setter)
        appender.setFrom(null);
        Object actualNull = fromField.get(appender);
        assertNull("The 'from' field should be null after setFrom(null)", actualNull);
    }
}
