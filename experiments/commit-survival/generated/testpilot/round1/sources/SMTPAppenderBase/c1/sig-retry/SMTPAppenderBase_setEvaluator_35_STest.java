package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SMTPAppenderBase_setEvaluator_35_STest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // no‑op for testing
        }

        @Override
        protected String makeSubject(Object event) {
            return "test-subject";
        }

        @Override
        protected PatternLayout<Object> makeNewToPatternLayout(String pattern) {
            PatternLayout<Object> layout = new PatternLayout<>();
            layout.setPattern(pattern);
            // ensure the layout has the same context as the appender
            layout.setContext(getContext());
            layout.start();
            return layout;
        }
    }

    @Test
    public void testSetEvaluator() {
        // Arrange: create appender and a mock evaluator
        TestSMTPAppender appender = new TestSMTPAppender();
        // start the appender so that it has a non‑null context (required by setEvaluator)
        appender.start();

        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = mock(EventEvaluator.class);

        // Act: set the evaluator
        appender.setEvaluator(mockEvaluator);

        // Assert: the evaluator is stored inside the appender
        assertSame("Evaluator should be stored in the appender", mockEvaluator, appender.getEvaluator());

        // Verify that the evaluator received the appender's context and was started
        verify(mockEvaluator, times(1)).setContext(appender.getContext());
        verify(mockEvaluator, times(1)).start();
    }
}
