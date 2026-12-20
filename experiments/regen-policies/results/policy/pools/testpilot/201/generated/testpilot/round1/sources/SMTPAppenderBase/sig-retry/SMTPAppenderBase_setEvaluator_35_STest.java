package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setEvaluator_35_STest {

    /**
     * Minimal concrete subclass of the abstract {@link SMTPAppenderBase}
     * that implements all required abstract methods with dummy behaviour.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op for the purpose of this test
        }

        @Override
        protected String makeSubject(Object event) {
            return "test-subject";
        }

        @Override
        protected String makeBody(Object event) {
            return "test-body";
        }

        @Override
        protected PatternLayout<Object> makeNewToPatternLayout(String pattern) {
            PatternLayout<Object> layout = new PatternLayout<>();
            layout.setPattern(pattern);
            layout.setContext(getContext());
            layout.start();
            return layout;
        }

        /** Expose the evaluator for the test (the base class does not provide a public getter). */
        public EventEvaluator<Object> getEvaluator() {
            // The protected field/evaluator accessor in the base class is used here.
            return super.getEvaluator();
        }
    }

    @Test
    public void testSetEvaluator() {
        // Arrange: create appender and a mock evaluator
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setContext(new ContextBase()); // give the appender a context
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);

        // Act: set the evaluator
        appender.setEvaluator(mockEvaluator);

        // Assert: the evaluator is stored inside the appender
        assertSame("Evaluator should be stored in the appender", mockEvaluator, appender.getEvaluator());

        // Assert: the evaluator's context is set to the appender's context
        Mockito.verify(mockEvaluator).setContext(appender.getContext());
    }
}
