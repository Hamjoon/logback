package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EvaluatorFilter_decide_Test {

    private EvaluatorFilter<String> filter;

    @Mock
    private EventEvaluator<String> evaluator;

    private static final String EVENT = "sample-event";

    private static final String DEFAULT_EVENT = "sample-event";

    @BeforeEach
    void setupBeforeEach() {
        filter = new EvaluatorFilter<>();
        // Default replies – individual tests may override.
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        // Inject the mocked evaluator (tests that need a null evaluator will replace it).
        filter.setEvaluator(evaluator);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test interference.
        reset(evaluator);
    }

    /**
     * Provides data for the "filter not started / evaluator not started" group.
     */
    private static Stream<Arguments> notStartedProvider() {
        return Stream.of(// filter not started, evaluator started
        Arguments.of(false, true, FilterReply.NEUTRAL, "Filter not started, evaluator started → NEUTRAL"), // filter started, evaluator not started
        Arguments.of(true, false, FilterReply.NEUTRAL, "Filter started, evaluator not started → NEUTRAL"), // both not started
        Arguments.of(false, false, FilterReply.NEUTRAL, "Both filter and evaluator not started → NEUTRAL"));
    }

    /**
     * Provides data for the normal evaluation paths (true / false) with configurable
     * onMatch / onMismatch values.
     */
    private static Stream<Arguments> evaluationProvider() {
        return Stream.of(// default onMatch/ onMismatch, evaluator true
        Arguments.of(true, true, true, FilterReply.ACCEPT, FilterReply.DENY, FilterReply.ACCEPT, "Default replies, evaluator true → ACCEPT"), // default onMatch/ onMismatch, evaluator false
        Arguments.of(true, true, false, FilterReply.ACCEPT, FilterReply.DENY, FilterReply.DENY, "Default replies, evaluator false → DENY"), // custom replies, evaluator true
        Arguments.of(true, true, true, FilterReply.DENY, FilterReply.ACCEPT, FilterReply.DENY, "Custom replies, evaluator true → onMatch (DENY)"), // custom replies, evaluator false
        Arguments.of(true, true, false, FilterReply.DENY, FilterReply.ACCEPT, FilterReply.ACCEPT, "Custom replies, evaluator false → onMismatch (ACCEPT)"), // both replies NEUTRAL, evaluator true
        Arguments.of(true, true, true, FilterReply.NEUTRAL, FilterReply.NEUTRAL, FilterReply.NEUTRAL, "Both replies NEUTRAL, evaluator true → NEUTRAL"), // both replies NEUTRAL, evaluator false
        Arguments.of(true, true, false, FilterReply.NEUTRAL, FilterReply.NEUTRAL, FilterReply.NEUTRAL, "Both replies NEUTRAL, evaluator false → NEUTRAL"));
    }

    /**
     * Provides data for the exception‑throwing scenarios.
     */
    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(// filter started → evaluate called → exception → NEUTRAL + log
        Arguments.of(true, true, true, "Filter started, evaluator throws → NEUTRAL + error logged"), // filter not started → short‑circuit, no exception propagated
        Arguments.of(false, true, false, "Filter not started, evaluator would throw → NEUTRAL (no log)"));
    }

    /**
     * Provides data for null‑event handling.
     */
    private static Stream<Arguments> nullEventProvider() {
        return Stream.of(// evaluator returns true for null event
        Arguments.of(true, false, FilterReply.ACCEPT, "Null event, evaluator true → onMatch (ACCEPT)"), // evaluator throws for null event
        Arguments.of(false, true, FilterReply.NEUTRAL, "Null event, evaluator throws → NEUTRAL + error logged"));
    }

    /**
     * Provides data for evaluator‑null handling.
     */
    private static Stream<Arguments> evaluatorNullProvider() {
        return Stream.of(// filter started → NPE expected
        Arguments.of(true, true, NullPointerException.class, "Filter started, evaluator null → NPE"), // filter not started → NEUTRAL (no NPE)
        Arguments.of(false, true, FilterReply.NEUTRAL, "Filter not started, evaluator null → NEUTRAL"));
    }

    @Test
    void decide_returnsNeutral_whenFilterNotStarted()throws Exception {
        // evaluator is started, but the filter itself is not.
        when(evaluator.isStarted()).thenReturn(true);
        // value irrelevant
        when(evaluator.evaluate(EVENT)).thenReturn(true);
        FilterReply result = filter.decide(EVENT);
        assertEquals(FilterReply.NEUTRAL, result, "When the filter is not started, decide() must return NEUTRAL");
    }

    @Test
    void decide_returnsNeutral_whenEvaluatorNotStarted() {
        // Start the filter so that filter.isStarted() == true
        filter.start();
        // Evaluator is not started.
        when(evaluator.isStarted()).thenReturn(false);
        FilterReply result = filter.decide(EVENT);
        assertEquals(FilterReply.NEUTRAL, result, "When the evaluator is not started, decide() must return NEUTRAL");
    }

    @Test
    void decide_returnsOnMatch_whenEvaluatorEvaluatesTrue() throws EvaluationException {
        filter.start();
        when(evaluator.isStarted()).thenReturn(true);
        when(evaluator.evaluate(EVENT)).thenReturn(true);
        FilterReply result = filter.decide(EVENT);
        assertEquals(FilterReply.ACCEPT, result, "When evaluator returns true, decide() must return the onMatch reply");
    }

    @Test
    void decide_returnsOnMismatch_whenEvaluatorEvaluatesFalse() throws EvaluationException {
        filter.start();
        when(evaluator.isStarted()).thenReturn(true);
        when(evaluator.evaluate(EVENT)).thenReturn(false);
        FilterReply result = filter.decide(EVENT);
        assertEquals(FilterReply.DENY, result, "When evaluator returns false, decide() must return the onMismatch reply");
    }

    @Test
    void decide_returnsNeutral_andLogsError_whenEvaluatorThrowsException() throws EvaluationException {
        filter.start();
        when(evaluator.isStarted()).thenReturn(true);
        EvaluationException evalEx = new EvaluationException("boom");
        when(evaluator.evaluate(EVENT)).thenThrow(evalEx);
        // Spy the filter to verify that addError is invoked.
        EvaluatorFilter<String> spyFilter = spy(filter);
        FilterReply result = spyFilter.decide(EVENT);
        assertEquals(FilterReply.NEUTRAL, result, "When evaluator throws EvaluationException, decide() must return NEUTRAL");
        // Verify that addError was called with the expected message and exception.
        verify(spyFilter, times(1)).addError(contains("Evaluator " + evaluator.getName() + " threw an exception"), eq(evalEx));
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("notStartedProvider")
    void decide_returnsNeutral_whenFilterOrEvaluatorNotStarted(boolean filterStarted, boolean evaluatorStarted, FilterReply expected, String description)throws Exception {
        // Arrange
        if (filterStarted) {
            filter.start();
        }
        when(evaluator.isStarted()).thenReturn(evaluatorStarted);
        // The evaluator's evaluate result is irrelevant because the method should short‑circuit.
        when(evaluator.evaluate(any())).thenReturn(true);
        // Act
        FilterReply result = filter.decide(DEFAULT_EVENT);
        // Assert
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{7}")
    @MethodSource("evaluationProvider")
    void decide_returnsConfiguredReply_basedOnEvaluatorResult(boolean filterStarted, boolean evaluatorStarted, boolean evaluatorResult, FilterReply onMatch, FilterReply onMismatch, FilterReply expected, String description) throws EvaluationException {
        // Arrange
        if (filterStarted) {
            filter.start();
        }
        filter.setOnMatch(onMatch);
        filter.setOnMismatch(onMismatch);
        when(evaluator.isStarted()).thenReturn(evaluatorStarted);
        when(evaluator.evaluate(any())).thenReturn(evaluatorResult);
        // Act
        FilterReply result = filter.decide(DEFAULT_EVENT);
        // Assert
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{4}")
    @MethodSource("exceptionProvider")
    void decide_returnsNeutral_andLogsError_whenEvaluatorThrows(boolean filterStarted, boolean evaluatorStarted, boolean evaluatorThrows, String description) throws EvaluationException {
        // Arrange
        if (filterStarted) {
            filter.start();
        }
        when(evaluator.isStarted()).thenReturn(evaluatorStarted);
        if (evaluatorThrows) {
            EvaluationException ex = new EvaluationException("boom");
            when(evaluator.evaluate(any())).thenThrow(ex);
        } else {
            // The evaluator should never be called when filter is not started.
            // No stubbing needed.
        }
        // Use a spy to verify addError is invoked only when evaluation occurs.
        EvaluatorFilter<String> spyFilter = spy(filter);
        // Act
        FilterReply result = spyFilter.decide(DEFAULT_EVENT);
        // Assert
        assertEquals(FilterReply.NEUTRAL, result, description);
        if (filterStarted && evaluatorThrows) {
            // Verify that addError was called with a message containing the evaluator name.
            verify(spyFilter, times(1)).addError(contains("Evaluator " + evaluator.getName() + " threw an exception"), any(EvaluationException.class));
        } else {
            // No error should be logged when the filter short‑circuits.
            verify(spyFilter, never()).addError(anyString(), any(Throwable.class));
        }
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("nullEventProvider")
    void decide_handlesNullEvent_correctly(boolean evaluatorReturnsTrue, boolean evaluatorThrows, FilterReply expected, String description) throws EvaluationException {
        // Arrange
        filter.start();
        when(evaluator.isStarted()).thenReturn(true);
        if (evaluatorThrows) {
            EvaluationException ex = new EvaluationException("null event boom");
            when(evaluator.evaluate(isNull())).thenThrow(ex);
        } else {
            when(evaluator.evaluate(isNull())).thenReturn(evaluatorReturnsTrue);
        }
        // Act
        FilterReply result = filter.decide(null);
        // Assert
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("evaluatorNullProvider")
    void decide_behaviourWhenEvaluatorIsNull(Object filterStartedObj, Object expectedObj, Class<? extends Throwable> expectedException, String description) {
        // Arrange
        boolean filterStarted = (boolean) filterStartedObj;
        if (filterStarted) {
            filter.start();
        }
        // Inject a null evaluator.
        filter.setEvaluator(null);
        // Act & Assert
        if (expectedException != null) {
            // Expecting an exception (NullPointerException)
            assertThrows(expectedException, () -> filter.decide(DEFAULT_EVENT), description);
        } else {
            // Expecting a FilterReply (NEUTRAL)
            FilterReply result = filter.decide(DEFAULT_EVENT);
            assertEquals(expectedObj, result, description);
        }
    }
}