package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EvaluatorFilter_getEvaluator_Test {

    private EvaluatorFilter<String> filter;

    @Mock
    private EventEvaluator<String> mockEvaluator;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        filter = new EvaluatorFilter<>();
    }

    /**
     * Provides different evaluator instances to verify that {@code getEvaluator()}
     * preserves reference identity for any supplied object.
     */
    private static Stream<EventEvaluator<String>> evaluatorProvider() {
        // Using the @Mock field is not possible in a static context, so we create
        // fresh mock instances here.
        return Stream.of(// a generic mock
        mock(EventEvaluator.class), // another distinct mock
        mock(EventEvaluator.class));
    }

    @Test
    void getEvaluator_returnsNullWhenNotSet() {
        // GIVEN: a newly created EvaluatorFilter with no evaluator configured
        // (setup performed in @BeforeEach)
        // WHEN
        EventEvaluator<String> result = filter.getEvaluator();
        // THEN
        assertNull(result, "Evaluator should be null when not set");
    }

    @Test
    void getEvaluator_returnsEvaluatorThatWasSet() {
        // GIVEN: an EvaluatorFilter with a mocked EventEvaluator set
        filter.setEvaluator(mockEvaluator);
        // WHEN
        EventEvaluator<String> result = filter.getEvaluator();
        // THEN
        assertSame(mockEvaluator, result, "getEvaluator should return the evaluator that was set");
    }

    @Test
    void getEvaluator_afterStart_returnsSameEvaluator() {
        // GIVEN: an evaluator has been set
        filter.setEvaluator(mockEvaluator);
        // AND: the filter is started (which may change internal state)
        filter.start();
        // WHEN
        EventEvaluator<String> result = filter.getEvaluator();
        // THEN
        assertSame(mockEvaluator, result, "Even after start() the same evaluator instance must be returned");
    }

    @ParameterizedTest(name = "Evaluator identity is preserved for evaluator instance #{index}")
    @MethodSource("evaluatorProvider")
    void getEvaluator_preservesReferenceIdentity(EventEvaluator<String> suppliedEvaluator) {
        // GIVEN: a fresh filter and a supplied evaluator instance
        filter.setEvaluator(suppliedEvaluator);
        // WHEN
        EventEvaluator<String> result = filter.getEvaluator();
        // THEN
        assertSame(suppliedEvaluator, result, "getEvaluator must return the exact same object that was passed to setEvaluator");
    }
}
