package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link EvaluatorFilter#setEvaluator(EventEvaluator)}.
 */
public class EvaluatorFilter_setEvaluator_3_STest {

    @Test
    public void testSetEvaluator() throws Exception {
        // Create the filter under test
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();

        // Mock an EventEvaluator<String>
        @SuppressWarnings("unchecked")
        EventEvaluator<String> evaluator = Mockito.mock(EventEvaluator.class);

        // First call to evaluate() returns true, second call returns false
        Mockito.when(evaluator.evaluate(Mockito.anyString()))
               .thenReturn(true, false);

        // Install the mock evaluator
        filter.setEvaluator(evaluator);

        // Starting the filter should succeed because an evaluator is present
        filter.start();
        assertTrue("Filter should be started after setting a non‑null evaluator", filter.isStarted());

        // First decision – evaluator returns true → onMatch (default NEUTRAL)
        FilterReply firstReply = filter.decide("firstMessage");
        assertThat(firstReply, Matchers.is(FilterReply.NEUTRAL));

        // Second decision – evaluator returns false → onMismatch (default DENY)
        FilterReply secondReply = filter.decide("secondMessage");
        assertThat(secondReply, Matchers.is(FilterReply.DENY));

        // Verify that the evaluator was invoked exactly twice with the expected arguments
        Mockito.verify(evaluator, Mockito.times(1)).evaluate("firstMessage");
        Mockito.verify(evaluator, Mockito.times(1)).evaluate("secondMessage");
        Mockito.verifyNoMoreInteractions(evaluator);
    }
}
