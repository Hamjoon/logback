package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.fail;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests that {@link EvaluatorFilter#setEvaluator(EventEvaluator)} correctly stores the
 * evaluator and that the filter delegates to it when {@code decide(...)} is invoked.
 */
public class EvaluatorFilter_setEvaluator_3_SBTest {

    @Test
    public void testSetEvaluator() {
        // Arrange: create filter and a mock evaluator
        EvaluatorFilter<Object> filter = new EvaluatorFilter<>();
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = Mockito.mock(EventEvaluator.class);
        Object event = new Object();

        try {
            // The evaluator will return true for the supplied event
            Mockito.when(mockEvaluator.evaluate(event)).thenReturn(true);
        } catch (EvaluationException e) {
            fail("Unexpected EvaluationException while stubbing mock evaluator");
        }

        // Act: set the evaluator, start the filter and invoke decide()
        filter.setEvaluator(mockEvaluator);
        filter.start();                     // <-- start the filter so it becomes active
        FilterReply reply = filter.decide(event);

        // Assert: the evaluator was called exactly once with the event
        try {
            Mockito.verify(mockEvaluator, Mockito.times(1)).evaluate(event);
        } catch (EvaluationException e) {
            fail("Unexpected EvaluationException while verifying mock evaluator");
        }

        // The default onMatch reply for EvaluatorFilter is NEUTRAL,
        // so the reply should be NEUTRAL when the evaluator returns true.
        assertThat(reply, Matchers.is(FilterReply.NEUTRAL));
    }
}
