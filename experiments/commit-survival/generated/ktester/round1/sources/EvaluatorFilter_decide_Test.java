package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EvaluatorFilter_decide_Test {

    // the filter under test
    private EvaluatorFilter<String> filter;

    // mock evaluator used in all tests
    @Mock
    private EventEvaluator<String> evaluator;

    @BeforeEach
    void setupBeforeEach() {
        // create a fresh filter instance before each test
        filter = new EvaluatorFilter<>();
        // inject the mock evaluator
        filter.setEvaluator(evaluator);
        // give the filter deterministic replies for match / mismatch
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
    }

    /**
     * Supplies arguments for {@link #decide_nullEvent_handling(boolean, FilterReply)}.
     *
     * @return a stream of {@link Arguments} where the first element is the
     *         evaluator's boolean result for a {@code null} event and the second
     *         element is the expected {@link FilterReply}.
     */
    private static Stream<Arguments> nullEventProvider() {
        // evaluator returns true → expect onMatch (ACCEPT)
        // evaluator returns false → expect onMismatch (DENY)
        return Stream.of(
                Arguments.of(true, FilterReply.ACCEPT),
                Arguments.of(false, FilterReply.DENY)
        );
    }

    @Test
    void decide_returnsNeutral_whenFilterNotStarted() throws Exception {
        // evaluator is started – the result must still be NEUTRAL because the filter itself is not started
        when(evaluator.isStarted()).thenReturn(true);
        when(evaluator.evaluate(anyString())).thenReturn(true);
        // DO NOT start the filter
        FilterReply reply = filter.decide("any event");
        assertEquals(FilterReply.NEUTRAL, reply,
                "When the filter itself is not started, decide() must return NEUTRAL");
    }

    @Test
    void decide_returnsNeutral_whenEvaluatorNotStarted() throws Exception {
        // start the filter so that filter.isStarted() == true
        filter.start();
        // evaluator reports not started – evaluation must be bypassed
        when(evaluator.isStarted()).thenReturn(false);
        // should never be called
        when(evaluator.evaluate(anyString())).thenReturn(true);
        FilterReply reply = filter.decide("any event");
        assertEquals(FilterReply.NEUTRAL, reply,
                "When the evaluator is not started, decide() must return NEUTRAL");
    }

    @Test
    void decide_returnsOnMatch_whenEvaluatorEvaluatesTrue() throws Exception {
        // both filter and evaluator are started
        when(evaluator.isStarted()).thenReturn(true);
        when(evaluator.evaluate("good event")).thenReturn(true);
        filter.start();
        FilterReply reply = filter.decide("good event");
        assertEquals(FilterReply.ACCEPT, reply,
                "When evaluator evaluates true, decide() must return the configured onMatch value");
    }

    @Test
    void decide_returnsOnMismatch_whenEvaluatorEvaluatesFalse() throws Exception {
        // both filter and evaluator are started
        when(evaluator.isStarted()).thenReturn(true);
        when(evaluator.evaluate("bad event")).thenReturn(false);
        filter.start();
        FilterReply reply = filter.decide("bad event");
        assertEquals(FilterReply.DENY, reply,
                "When evaluator evaluates false, decide() must return the configured onMismatch value");
    }

    @Test
    void decide_returnsNeutral_andLogsError_whenEvaluatorThrowsException() throws Exception {
        // both filter and evaluator are started
        when(evaluator.isStarted()).thenReturn(true);
        EvaluationException evalEx = new EvaluationException("boom");
        when(evaluator.evaluate(anyString())).thenThrow(evalEx);
        filter.start();

        // spy the filter to verify that addError is invoked
        EvaluatorFilter<String> spyFilter = spy(filter);

        FilterReply reply = spyFilter.decide("event causing exception");
        assertEquals(FilterReply.NEUTRAL, reply,
                "When evaluator throws EvaluationException, decide() must return NEUTRAL");

        // verify that the error was reported via addError (protected method in ContextAwareBase)
        verify(spyFilter, times(1))
                .addError(contains("Evaluator " + evaluator.getName() + " threw an exception"), eq(evalEx));
    }

    @Test
    void decide_returnsNeutral_whenBothNotStarted() throws Exception {
        // neither filter nor evaluator are started
        when(evaluator.isStarted()).thenReturn(false);
        // should be ignored
        when(evaluator.evaluate(anyString())).thenReturn(true);
        // filter.start() is NOT called
        FilterReply reply = filter.decide("any event");
        assertEquals(FilterReply.NEUTRAL, reply,
                "When both filter and evaluator are not started, decide() must return NEUTRAL");
    }

    @Test
    void decide_throwsNullPointerException_whenEvaluatorIsNull() {
        // remove the evaluator reference
        filter.setEvaluator(null);
        // filter is started, but evaluator is null
        filter.start();
        assertThrows(NullPointerException.class,
                () -> filter.decide("any event"),
                "When evaluator is null, decide() should throw NullPointerException");
    }

    @ParameterizedTest(name = "null event → evaluator returns {0} → expect {1}")
    @MethodSource("nullEventProvider")
    void decide_nullEvent_handling(boolean evaluatorResult, FilterReply expectedReply) throws Exception {
        // both filter and evaluator are started
        when(evaluator.isStarted()).thenReturn(true);
        when(evaluator.evaluate(null)).thenReturn(evaluatorResult);
        filter.start();
        FilterReply reply = filter.decide(null);
        assertEquals(expectedReply, reply,
                "When evaluator returns " + evaluatorResult + " for a null event, decide() must return " + expectedReply);
    }
}