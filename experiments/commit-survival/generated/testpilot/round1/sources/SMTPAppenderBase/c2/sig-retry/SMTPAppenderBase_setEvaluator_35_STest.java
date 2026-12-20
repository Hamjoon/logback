package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Test for {@link SMTPAppenderBase#setEvaluator(EventEvaluator)}.
 */
public class SMTPAppenderBase_setEvaluator_35_STest {

    // Minimal concrete implementation of the abstract SMTPAppenderBase
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op for testing
        }

        // The abstract methods required by SMTPAppenderBase
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Not needed for this test – return null
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String pattern) {
            // Not needed for this test – return null
            return null;
        }
    }

    @Test
    public void testSetEvaluator() throws Exception {
        // Arrange: create appender and a mock evaluator
        DummySMTPAppender appender = new DummySMTPAppender();
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = Mockito.mock(EventEvaluator.class);

        // Act: set the evaluator
        appender.setEvaluator(mockEvaluator);

        // Assert: the private field 'evaluator' now holds the same instance
        Field evaluatorField = SMTPAppenderBase.class.getDeclaredField("evaluator");
        evaluatorField.setAccessible(true);
        Object fieldValue = evaluatorField.get(appender);

        assertSame("SMTPAppenderBase#setEvaluator should store the supplied evaluator",
                mockEvaluator, fieldValue);
    }
}
