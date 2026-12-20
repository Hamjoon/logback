package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setEvaluator_35_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} required for testing.
     * The abstract layout‑creation methods are stubbed with {@code null} because the
     * test only exercises {@link SMTPAppenderBase#setEvaluator(EventEvaluator)}.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected Layout<Object> makeSubjectLayout() {
            return null;
        }

        @Override
        protected Layout<Object> makeBodyLayout() {
            return null;
        }

        /**
         * New abstract method introduced in recent versions of Logback.
         * For the purpose of this test we can safely return {@code null}
         * because the method is never invoked.
         */
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }
    }

    @Test
    public void testSetEvaluator() throws Exception {
        // Arrange: create the appender and a mock evaluator
        DummySMTPAppender appender = new DummySMTPAppender();
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);

        // Use reflection to access the private field that stores the evaluator
        Field evaluatorField = SMTPAppenderBase.class.getDeclaredField("eventEvaluator");
        evaluatorField.setAccessible(true);

        // Pre‑condition: the field should be null before setEvaluator is called
        assertNull("eventEvaluator should be null before setEvaluator()", evaluatorField.get(appender));

        // Act: set the evaluator
        appender.setEvaluator(mockEvaluator);

        // Assert: the private field now references the mock evaluator
        assertSame("eventEvaluator should reference the evaluator passed to setEvaluator()",
                mockEvaluator, evaluatorField.get(appender));
    }
}
