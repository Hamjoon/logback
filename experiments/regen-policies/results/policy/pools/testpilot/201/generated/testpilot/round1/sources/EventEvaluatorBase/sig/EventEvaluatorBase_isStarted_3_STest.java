package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link EventEvaluatorBase#isStarted()}.
 */
public class EventEvaluatorBase_isStarted_3_STest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete implementation of the abstract EventEvaluatorBase
        EventEvaluatorBase<Object> evaluator = new EventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // Simple stub implementation – not relevant for the isStarted test
                return false;
            }
        };

        // Initially the evaluator must not be started
        assertThat("Initially not started", evaluator.isStarted(), Matchers.is(false));

        // After calling start() it should report as started
        evaluator.start();
        assertThat("After start() it should be started", evaluator.isStarted(), Matchers.is(true));

        // After calling stop() it should report as not started again
        evaluator.stop();
        assertThat("After stop() it should not be started", evaluator.isStarted(), Matchers.is(false));
    }
}
