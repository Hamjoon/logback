package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class EvaluatorFilter_setEvaluator_3_STest {

    @Test
    public void testSetEvaluator() throws Exception {
        // Create the filter and a mock evaluator
        EvaluatorFilter<Object> filter = new EvaluatorFilter<>();
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);

        // The EvaluatorFilter checks that the evaluator is started before it can start.
        // Make the mock report that it is started.
        Mockito.when(mockEvaluator.isStarted()).thenReturn(true);

        // Set the evaluator
        filter.setEvaluator(mockEvaluator);

        // Verify that the private field 'evaluator' now holds the mock instance
        Field evaluatorField = EvaluatorFilter.class.getDeclaredField("evaluator");
        evaluatorField.setAccessible(true);
        Object fieldValue = evaluatorField.get(filter);
        assertSame("Evaluator field should reference the mock set via setEvaluator()", mockEvaluator, fieldValue);

        // Configure the filter's replies for match / mismatch
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);

        // Prepare a dummy event and stub the evaluator to return true
        Object dummyEvent = new Object();
        Mockito.when(mockEvaluator.evaluate(dummyEvent)).thenReturn(true);

        // Start the filter (it should start successfully now that an evaluator is present and started)
        filter.start();
        assertTrue("Filter should be started after a valid evaluator is set", filter.isStarted());

        // Verify that the filter uses the evaluator and returns the expected reply
        FilterReply reply = filter.decide(dummyEvent);
        assertEquals("When evaluator returns true, filter should return the onMatch reply",
                FilterReply.ACCEPT, reply);

        // Now make the evaluator return false and verify the onMismatch reply
        Mockito.when(mockEvaluator.evaluate(dummyEvent)).thenReturn(false);
        reply = filter.decide(dummyEvent);
        assertEquals("When evaluator returns false, filter should return the onMismatch reply",
                FilterReply.DENY, reply);
    }
}
