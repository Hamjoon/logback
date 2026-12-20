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
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EvaluatorFilter_decide_Test {

    /**
     * The filter under test – a concrete instance (generic type Object).
     */
    private EvaluatorFilter<Object> filter;

    /**
     * Mocked evaluator that will be injected into the filter.
     */
    @Mock
    private EventEvaluator<Object> evaluatorMock;

    /**
     * A dummy event object used for all invocations.
     */
    private final Object dummyEvent = new Object();

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh filter for each test.
        filter = new EvaluatorFilter<>();
        // Inject the mocked evaluator.
        filter.setEvaluator(evaluatorMock);
        // Configure the filter's reply values – the defaults are NEUTRAL,
        // but we want to be able to assert the onMatch/onMismatch paths.
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the filter is stopped after each test to avoid side‑effects.
        if (filter.isStarted()) {
            filter.stop();
        }
    }

    private static Stream<Arguments> provideCustomReplyCases() {
        return Stream.of(// Evaluator returns true → onMatch = ACCEPT
        Arguments.of(true, true, true, new Object(), FilterReply.ACCEPT, FilterReply.DENY, FilterReply.ACCEPT), // Evaluator returns false → onMismatch = DENY
        Arguments.of(true, true, false, new Object(), FilterReply.ACCEPT, FilterReply.DENY, FilterReply.DENY));
    }

    private static Stream<Arguments> provideDefaultNeutralCases() {
        Object sampleEvent = new Object();
        return Stream.of(Arguments.of(true, true, true, sampleEvent), Arguments.of(true, true, false, sampleEvent));
    }

    private static Stream<Arguments> provideSwappedReplyCases() {
        Object sampleEvent = new Object();
        return Stream.of(// evaluator true → onMatch = DENY
        Arguments.of(true, true, true, sampleEvent, FilterReply.DENY, FilterReply.ACCEPT, FilterReply.DENY), // evaluator false → onMismatch = ACCEPT
        Arguments.of(true, true, false, sampleEvent, FilterReply.DENY, FilterReply.ACCEPT, FilterReply.ACCEPT));
    }

    private static Stream<Arguments> provideNullEventCases() {
        return Stream.of(// true → ACCEPT
        Arguments.of(true, true, true, FilterReply.ACCEPT, FilterReply.DENY, FilterReply.ACCEPT), // false → DENY
        Arguments.of(true, true, false, FilterReply.ACCEPT, FilterReply.DENY, FilterReply.DENY));
    }

    @Test
    void decide_returnsNeutral_whenFilterNotStarted()throws Exception {
        // Filter is not started (default state) and evaluator.isStarted() is irrelevant.
        when(evaluatorMock.isStarted()).thenReturn(true);
        // would be ACCEPT if started
        when(evaluatorMock.evaluate(dummyEvent)).thenReturn(true);
        FilterReply reply = filter.decide(dummyEvent);
        assertEquals(FilterReply.NEUTRAL, reply, "When the filter is not started, decide() must return NEUTRAL");
    }

    @Test
    void decide_returnsNeutral_whenEvaluatorNotStarted() {
        // Start the filter but leave the evaluator in a non‑started state.
        filter.start();
        when(evaluatorMock.isStarted()).thenReturn(false);
        FilterReply reply = filter.decide(dummyEvent);
        assertEquals(FilterReply.NEUTRAL, reply, "When the evaluator is not started, decide() must return NEUTRAL");
    }

    @Test
    void decide_returnsOnMatch_whenEvaluatorEvaluatesTrue()throws Exception {
        // Both filter and evaluator are started and evaluation returns true.
        filter.start();
        when(evaluatorMock.isStarted()).thenReturn(true);
        when(evaluatorMock.evaluate(dummyEvent)).thenReturn(true);
        FilterReply reply = filter.decide(dummyEvent);
        assertEquals(FilterReply.ACCEPT, reply, "When evaluator returns true, decide() must return the onMatch reply");
    }

    @Test
    void decide_returnsOnMismatch_whenEvaluatorEvaluatesFalse()throws Exception {
        // Both filter and evaluator are started and evaluation returns false.
        filter.start();
        when(evaluatorMock.isStarted()).thenReturn(true);
        when(evaluatorMock.evaluate(dummyEvent)).thenReturn(false);
        FilterReply reply = filter.decide(dummyEvent);
        assertEquals(FilterReply.DENY, reply, "When evaluator returns false, decide() must return the onMismatch reply");
    }

    @Test
    void decide_returnsNeutralAndLogsError_whenEvaluatorThrowsException()throws Exception {
        // Both filter and evaluator are started; evaluator throws an EvaluationException.
        filter.start();
        when(evaluatorMock.isStarted()).thenReturn(true);
        when(evaluatorMock.getName()).thenReturn("mockEvaluator");
        when(evaluatorMock.evaluate(dummyEvent)).thenThrow(new EvaluationException("boom"));
        // Spy on the filter to verify that addError(..) is invoked.
        EvaluatorFilter<Object> spyFilter = spy(filter);
        // re‑inject the same mock after spying
        spyFilter.setEvaluator(evaluatorMock);
        FilterReply reply = spyFilter.decide(dummyEvent);
        assertEquals(FilterReply.NEUTRAL, reply, "When evaluator throws, decide() must return NEUTRAL");
        // Verify that the error handling path was exercised.
        verify(spyFilter).addError(contains("Evaluator mockEvaluator threw an exception"), any(EvaluationException.class));
    }

    /**
     * Group: Evaluator returns true / false with custom onMatch/onMismatch values.
     * Covers:
     *   - true → custom onMatch
     *   - false → custom onMismatch
     */
    @ParameterizedTest(name = "{index}: evaluatorResult={2}, onMatch={4}, onMismatch={5} ⇒ expected={6}")
    @MethodSource("provideCustomReplyCases")
    void decide_respectsCustomReplies(boolean filterStarted, boolean evaluatorStarted, boolean evaluatorResult, Object event, FilterReply onMatch, FilterReply onMismatch, FilterReply expected)throws Exception {
        // Arrange
        if (filterStarted) {
            filter.start();
        }
        when(evaluatorMock.isStarted()).thenReturn(evaluatorStarted);
        when(evaluatorMock.evaluate(event)).thenReturn(evaluatorResult);
        filter.setOnMatch(onMatch);
        filter.setOnMismatch(onMismatch);
        // Act
        FilterReply reply = filter.decide(event);
        // Assert
        assertEquals(expected, reply);
    }

    /**
     * Group: Default replies (both NEUTRAL).  Even when evaluator returns true/false,
     * the filter should return NEUTRAL because the configured replies are NEUTRAL.
     */
    @ParameterizedTest(name = "{index}: evaluatorResult={2} ⇒ expected=NEUTRAL")
    @MethodSource("provideDefaultNeutralCases")
    void decide_returnsNeutralWhenRepliesAreNeutral(boolean filterStarted, boolean evaluatorStarted, boolean evaluatorResult, Object event)throws Exception {
        // Arrange
        if (filterStarted) {
            filter.start();
        }
        when(evaluatorMock.isStarted()).thenReturn(evaluatorStarted);
        when(evaluatorMock.evaluate(event)).thenReturn(evaluatorResult);
        filter.setOnMatch(FilterReply.NEUTRAL);
        filter.setOnMismatch(FilterReply.NEUTRAL);
        // Act
        FilterReply reply = filter.decide(event);
        // Assert
        assertEquals(FilterReply.NEUTRAL, reply);
    }

    /**
     * Group: Swapped replies (onMatch = DENY, onMismatch = ACCEPT).
     */
    @ParameterizedTest(name = "{index}: evaluatorResult={2} ⇒ expected={5}")
    @MethodSource("provideSwappedReplyCases")
    void decide_respectsSwappedReplies(boolean filterStarted, boolean evaluatorStarted, boolean evaluatorResult, Object event, FilterReply onMatch, FilterReply onMismatch, FilterReply expected)throws Exception {
        // Arrange
        if (filterStarted) {
            filter.start();
        }
        when(evaluatorMock.isStarted()).thenReturn(evaluatorStarted);
        when(evaluatorMock.evaluate(event)).thenReturn(evaluatorResult);
        filter.setOnMatch(onMatch);
        filter.setOnMismatch(onMismatch);
        // Act
        FilterReply reply = filter.decide(event);
        // Assert
        assertEquals(expected, reply);
    }

    /**
     * Group: Null event handling.
     * The evaluator mock is configured to accept a {@code null} argument.
     */
    @ParameterizedTest(name = "{index}: evaluatorResult={2} with null event ⇒ expected={5}")
    @MethodSource("provideNullEventCases")
    void decide_handlesNullEvent(boolean filterStarted, boolean evaluatorStarted, boolean evaluatorResult, FilterReply onMatch, FilterReply onMismatch, FilterReply expected)throws Exception {
        // Arrange
        if (filterStarted) {
            filter.start();
        }
        when(evaluatorMock.isStarted()).thenReturn(evaluatorStarted);
        // Use isNull() matcher to accept a null argument.
        when(evaluatorMock.evaluate(isNull())).thenReturn(evaluatorResult);
        filter.setOnMatch(onMatch);
        filter.setOnMismatch(onMismatch);
        // Act
        FilterReply reply = filter.decide(null);
        // Assert
        assertEquals(expected, reply);
    }

    /**
     * Group: Evaluator is null (NPE expected).
     * The filter is started so that the code reaches {@code evaluator.isStarted()}.
     */
    @Test
    void decide_throwsNullPointerException_whenEvaluatorIsNull() {
        // Arrange
        // make filter.isStarted() true
        filter.start();
        // inject null evaluator
        filter.setEvaluator(null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> filter.decide(dummyEvent), "When evaluator is null and filter is started, decide() should throw NPE");
    }

    /**
     * Group: Evaluator.evaluate throws unchecked exception.
     * The method does not catch unchecked exceptions, so they should propagate.
     */
    @Test
    void decide_propagatesUncheckedException_fromEvaluator()throws Exception {
        // Arrange
        filter.start();
        when(evaluatorMock.isStarted()).thenReturn(true);
        when(evaluatorMock.evaluate(dummyEvent)).thenThrow(new IllegalStateException("boom"));
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> filter.decide(dummyEvent), "Unchecked exceptions from evaluator.evaluate should propagate");
        assertEquals("boom", ex.getMessage());
    }
}