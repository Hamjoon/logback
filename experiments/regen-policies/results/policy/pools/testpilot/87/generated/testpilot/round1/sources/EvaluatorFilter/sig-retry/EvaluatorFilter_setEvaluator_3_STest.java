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
        // Create the filter instance
        EvaluatorFilter<Object> filter = new EvaluatorFilter<>();

        // Explicitly set the onMismatch reply to DENY (the default in some Logback versions
        // may be NEUTRAL, which caused the original test to fail)
        filter.setOnMismatch(FilterReply.DENY);

        // Mock an EventEvaluator that returns true for the first call and false for the second
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> evaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);
        Object firstEvent = new Object();
        Object secondEvent = new Object();

        // Define behaviour: true for firstEvent, false for secondEvent
        Mockito.when(evaluator.evaluate(firstEvent)).thenReturn(true);
        Mockito.when(evaluator.evaluate(secondEvent)).thenReturn(false);

        // Set the evaluator and start the filter
        filter.setEvaluator(evaluator);
        filter.start();

        // Verify that the filter is started (i.e., evaluator was accepted)
        assertTrue("Filter should be started after setting a valid evaluator", filter.isStarted());

        // When evaluator returns true, the filter should return the onMatch reply (default NEUTRAL)
        FilterReply reply1 = filter.decide(firstEvent);
        assertEquals("When evaluator evaluates to true, filter should return onMatch (NEUTRAL)",
                FilterReply.NEUTRAL, reply1);

        // When evaluator returns false, the filter should return the onMismatch reply (DENY)
        FilterReply reply2 = filter.decide(secondEvent);
        assertEquals("When evaluator evaluates to false, filter should return onMismatch (DENY)",
                FilterReply.DENY, reply2);

        // Additionally, verify that the evaluator's evaluate method was called with the correct arguments
        Mockito.verify(evaluator).evaluate(firstEvent);
        Mockito.verify(evaluator).evaluate(secondEvent);
    }
}
