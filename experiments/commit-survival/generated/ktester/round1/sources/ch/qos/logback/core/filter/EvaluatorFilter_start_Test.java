package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EvaluatorFilter_start_Test {

    /**
     * Ensure no leftover interactions remain after a test.
     */
    @AfterEach
    void teardownAfterEach() {
        // Verify that there are no unexpected interactions.
        Mockito.validateMockitoUsage();
    }

    /**
     * When an {@link EventEvaluator} is supplied the filter should delegate to the
     * superclass {@code start()} implementation and become started.
     */
    @Test
    void start_whenEvaluatorIsSet_shouldStartFilter() {
        // given: a fresh filter instance with a mocked evaluator
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        @SuppressWarnings("unchecked")
        EventEvaluator<String> evaluator = mock(EventEvaluator.class);
        filter.setEvaluator(evaluator);
        filter.setName("test-filter");
        // when: start() is invoked
        filter.start();
        // then: the filter reports that it has been started
        assertTrue(filter.isStarted(), "Filter should be started when an evaluator is set");
    }

    /**
     * When no {@link EventEvaluator} is set the filter must not start and must
     * report an error via {@code addError}.
     */
    @Test
    void start_whenEvaluatorIsNull_shouldNotStartAndAddError() {
        // given: a filter without an evaluator; we spy it to capture addError()
        EvaluatorFilter<String> realFilter = new EvaluatorFilter<>();
        realFilter.setName("null-evaluator-filter");
        EvaluatorFilter<String> filter = spy(realFilter);
        // Ensure the spy delegates to the real start() implementation
        doCallRealMethod().when(filter).start();
        // when: start() is invoked
        filter.start();
        // then: filter must not be started
        assertFalse(filter.isStarted(), "Filter must not be started when evaluator is null");
        // and: an error message containing the filter name must have been logged
        verify(filter, times(1)).addError(contains("No evaluator set for filter null-evaluator-filter"));
    }
}
