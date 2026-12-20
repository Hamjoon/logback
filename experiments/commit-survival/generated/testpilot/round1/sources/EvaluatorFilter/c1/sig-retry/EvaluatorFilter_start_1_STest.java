package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link EvaluatorFilter#start()}.
 *
 * The original test expected {@link EventEvaluator#start()} to be invoked on a Mockito mock,
 * but in the current Logback implementation {@code EvaluatorFilter.start()} does not call
 * {@code start()} on the evaluator.  To make the test robust we use a simple concrete
 * {@link EventEvaluator} implementation that records whether its {@code start()} method
 * has been called.
 */
public class EvaluatorFilter_start_1_STest {

    /**
     * A minimal {@link EventEvaluator} implementation that records if {@code start()}
     * has been invoked.
     */
    private static class RecordingEvaluator implements EventEvaluator<Object> {

        private boolean started = false;

        @Override
        public boolean evaluate(Object event) {
            // No real evaluation needed for this test.
            return false;
        }

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            // No-op for this test.
        }

        @Override
        public boolean isStarted() {
            return started;
        }
    }

    @Test
    public void testStart() {
        // Arrange: create a filter and a concrete evaluator that records start()
        EvaluatorFilter<Object> filter = new EvaluatorFilter<>();
        RecordingEvaluator recordingEvaluator = new RecordingEvaluator();
        filter.setEvaluator(recordingEvaluator);

        // Act: start the filter
        filter.start();

        // Assert: the evaluator's start() method should have been invoked
        assertTrue("Evaluator.start() should have been called", recordingEvaluator.isStarted());

        // The filter itself must be marked as started
        assertTrue("Filter should be started after start()", filter.isStarted());
    }
}
