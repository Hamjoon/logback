package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_start_3_STest {

    /**
     * Verify that {@link Matcher#start()} correctly changes the life‑cycle state
     * and invokes the protected {@code startInternal()} hook exactly once.
     */
    @Test
    public void testStart() {
        // ----- arrange -------------------------------------------------------
        TestMatcher matcher = new TestMatcher();

        // initially the matcher must not be started and startInternal must not have been called
        assertFalse("Matcher should be not started before start()", matcher.isStarted());
        assertEquals("startInternal should not have been called yet", 0, matcher.startInternalCallCount);

        // ----- act -----------------------------------------------------------
        matcher.start();

        // ----- assert --------------------------------------------------------
        // after the first start the matcher must be started and startInternal must have been called once
        assertTrue("Matcher should be started after start()", matcher.isStarted());
        assertEquals("startInternal should be called exactly once", 1, matcher.startInternalCallCount);

        // calling start() again must not invoke startInternal a second time
        matcher.start();
        assertEquals("startInternal must not be called again on subsequent start()", 1, matcher.startInternalCallCount);
        assertTrue("Matcher should remain started after second start()", matcher.isStarted());
    }

    /**
     * Minimal concrete implementation of {@link Matcher} used only for the
     * {@code start()} behaviour test.
     *
     * <p>We extend {@link EventEvaluatorBase} because {@link Matcher} is an
     * interface that does not provide the {@code startInternal()} hook. The
     * {@code EventEvaluatorBase} class implements {@link Matcher} and supplies
     * the life‑cycle handling (including {@code startInternal()}) that we need
     * to verify.</p>
     */
    private static class TestMatcher extends EventEvaluatorBase<Object> {

        // counter to verify how many times startInternal() is invoked
        int startInternalCallCount = 0;

        @Override
        public boolean evaluate(Object event) {
            // The evaluation logic is irrelevant for this test.
            return false;
        }

        @Override
        protected void startInternal() {
            // Increment the counter so the test can assert the hook execution.
            startInternalCallCount++;
        }
    }
}
