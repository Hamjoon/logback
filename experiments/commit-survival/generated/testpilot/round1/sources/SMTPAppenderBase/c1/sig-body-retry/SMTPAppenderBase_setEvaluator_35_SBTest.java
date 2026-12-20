package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setEvaluator_35_SBTest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected String makeSubject(Object event) {
            return "test-subject";
        }

        // The abstract class also expects a layout; we provide a dummy implementation.
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // For the purpose of this test we do not need a real layout.
            // Returning null is acceptable because the test never uses the layout.
            return null;
        }

        // The abstract class also expects start/stop implementations; we keep them no‑ops.
        @Override
        public void start() {
            // No‑op for this test
        }

        @Override
        public void stop() {
            // No‑op for this test
        }
    }

    @Test
    public void testSetEvaluator() {
        // Arrange: create appender and a mock evaluator
        TestSMTPAppender appender = new TestSMTPAppender();
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);

        // Act: set the evaluator
        appender.setEvaluator(mockEvaluator);

        // Assert: the internal field 'eventEvaluator' must reference the mock we supplied
        try {
            Field evaluatorField = SMTPAppenderBase.class.getDeclaredField("eventEvaluator");
            evaluatorField.setAccessible(true);
            Object storedEvaluator = evaluatorField.get(appender);
            assertSame("SMTPAppenderBase should store the supplied evaluator", mockEvaluator, storedEvaluator);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while accessing eventEvaluator field: " + e);
        }
    }
}
