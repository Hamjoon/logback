package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class EvaluatorFilter_start_1_STest {

    /**
     * Minimal {@link EventEvaluator} implementation that records whether {@code start()}
     * has been invoked.  All other methods are no‑ops because they are not relevant for
     * this test.
     */
    private static class SimpleEvaluator implements EventEvaluator<Object> {

        private boolean started = false;

        @Override
        public boolean evaluate(Object event) {
            return false;
        }

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        public void setContext(Context context) {
            // no‑op
        }

        @Override
        public Context getContext() {
            return null;
        }

        @Override
        public void addError(String msg) {
            // no‑op
        }

        @Override
        public void addInfo(String msg) {
            // no‑op
        }
    }

    @Test
    public void testStart() {
        // Arrange: create a filter and a spy of a simple evaluator that does not throw
        EvaluatorFilter<Object> filter = new EvaluatorFilter<>();
        SimpleEvaluator realEvaluator = new SimpleEvaluator();
        SimpleEvaluator spyEvaluator = spy(realEvaluator); // spy to verify interaction

        filter.setEvaluator(spyEvaluator);

        // Act: start the filter
        filter.start();

        // Assert: the filter should be started and the evaluator's start() should have been invoked
        assertTrue("Filter should be started when evaluator is present and starts without error",
                filter.isStarted());
        verify(spyEvaluator, times(1)).start();
    }
}
