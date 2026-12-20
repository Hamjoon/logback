package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.FilterReply;

@ExtendWith(MockitoExtension.class)
class EvaluatorFilter_getEvaluator_Test {

    /**
     * The filter under test.
     */
    private EvaluatorFilter<Object> filter;

    /**
     * A mock {@link EventEvaluator} used to verify the getter returns the exact instance set.
     */
    @Mock
    private EventEvaluator<Object> mockEvaluator;

    /**
     * Second mock evaluator used to test replacement behaviour.
     */
    @Mock
    private EventEvaluator<Object> secondMockEvaluator;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh filter for each test to avoid cross‑test contamination.
        filter = new EvaluatorFilter<>();
    }

    @Test
    void getEvaluator_returnsNullWhenNotSet() {
        // GIVEN – a freshly created filter (set up in @BeforeEach)
        // WHEN
        EventEvaluator<Object> result = filter.getEvaluator();
        // THEN
        assertNull(result, "Evaluator should be null when not configured");
    }

    @Test
    void getEvaluator_returnsSameInstanceAfterSet() {
        // GIVEN – a filter and a mocked evaluator
        filter.setEvaluator(mockEvaluator);
        // WHEN
        EventEvaluator<Object> result = filter.getEvaluator();
        // THEN
        assertSame(mockEvaluator, result, "Getter should return the exact evaluator instance that was set");
    }

    @Test
    void getEvaluator_stillReturnsSameInstanceAfterStart() {
        // GIVEN – an evaluator has been set
        filter.setEvaluator(mockEvaluator);
        // Ensure start() does not throw; the base implementation may rely on internal state,
        // but for this unit test we only care that it does not alter the evaluator field.
        filter.start();
        // WHEN
        EventEvaluator<Object> result = filter.getEvaluator();
        // THEN
        assertSame(mockEvaluator, result, "Calling start() must not replace or clear the previously set evaluator");
    }

    @Test
    void setEvaluator_replacesExistingEvaluator() {
        // GIVEN – an initial evaluator
        filter.setEvaluator(mockEvaluator);
        assertSame(mockEvaluator, filter.getEvaluator(), "Pre‑condition: first evaluator should be stored");
        // WHEN – set a different evaluator
        filter.setEvaluator(secondMockEvaluator);
        // THEN
        assertSame(secondMockEvaluator, filter.getEvaluator(), "The evaluator should be replaced by the newly supplied instance");
    }

    @Test
    void setEvaluator_nullClearsEvaluator() {
        // GIVEN – a non‑null evaluator is already set
        filter.setEvaluator(mockEvaluator);
        assertNotNull(filter.getEvaluator(), "Pre‑condition: evaluator should be non‑null before clearing");
        // WHEN – setEvaluator(null) is called
        filter.setEvaluator(null);
        // THEN
        assertNull(filter.getEvaluator(), "Setting evaluator to null must clear the internal reference");
    }
}
