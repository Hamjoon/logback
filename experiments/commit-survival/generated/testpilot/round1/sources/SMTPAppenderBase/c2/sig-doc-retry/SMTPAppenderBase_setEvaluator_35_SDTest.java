package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.pattern.PatternLayout;
import ch.qos.logback.core.spi.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link SMTPAppenderBase#setEvaluator(EventEvaluator)}.
 */
public class SMTPAppenderBase_setEvaluator_35_SDTest {

    /**
     * Concrete subclass of {@link SMTPAppenderBase} exposing the protected
     * {@code evaluator} field via a getter so that the test can verify the
     * effect of {@code setEvaluator(...)}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op for testing
        }

        @Override
        protected String makeSubject(Object event) {
            return "test-subject";
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            // Minimal implementation sufficient for the test
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            layout.start();
            return layout;
        }

        /**
         * Expose the protected evaluator for verification.
         */
        EventEvaluator<Object> getEvaluator() {
            return this.evaluator;
        }
    }

    @Test
    public void testSetEvaluator() {
        // Arrange: create the appender and a mock evaluator
        TestSMTPAppender appender = new TestSMTPAppender();
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = Mockito.mock(EventEvaluator.class);

        // Act: set the evaluator
        appender.setEvaluator(mockEvaluator);

        // Assert: the internal evaluator reference must be the same mock instance
        assertSame("Evaluator should be set to the provided mock instance",
                mockEvaluator, appender.getEvaluator());
    }
}
