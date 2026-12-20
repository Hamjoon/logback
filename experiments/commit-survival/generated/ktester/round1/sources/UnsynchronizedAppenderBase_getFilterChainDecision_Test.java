package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class UnsynchronizedAppenderBase_getFilterChainDecision_Test {

    private TestAppender<String> appender;

    /**
     * A generic event used as the argument for the filter chain.
     */
    private static final String EVENT = "test-event";

    /**
     * A generic event used as the argument for the filter chain.
     */
    private static final String DEFAULT_EVENT = "test-event";

    /**
     * Simple concrete appender used only for testing the filter chain logic.
     */
    private static class TestAppender<E> extends UnsynchronizedAppenderBase<E> {

        @Override
        protected void append(E eventObject) {
            // No‑op – not needed for these tests.
        }
    }

    /**
     * Container for arguments used by the parameterized basic‑behaviour test.
     */
    private static class ArgumentsHolder {

        final String event;

        final List<Filter<String>> filters;

        final FilterReply expected;

        ArgumentsHolder(String event, List<Filter<String>> filters, FilterReply expected) {
            this.event = event;
            this.filters = filters;
            this.expected = expected;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender instance for every test.
        appender = new TestAppender<>();
        // The appender must be started for the filter chain to be consulted.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side effects.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for the basic behaviour group
     * -------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> basicBehaviourProvider() {
        return Stream.of(// No filters attached → NEUTRAL
        new ArgumentsHolder("test-event-1", List.of(), FilterReply.NEUTRAL), // Single DENY filter → DENY
        new ArgumentsHolder("test-event-2", List.of(filterReturning(FilterReply.DENY)), FilterReply.DENY), // First NEUTRAL, second ACCEPT → ACCEPT
        new ArgumentsHolder("test-event-3", List.of(filterReturning(FilterReply.NEUTRAL), filterReturning(FilterReply.ACCEPT)), FilterReply.ACCEPT), // All NEUTRAL → NEUTRAL
        new ArgumentsHolder("test-event-4", List.of(filterReturning(FilterReply.NEUTRAL), filterReturning(FilterReply.NEUTRAL)), FilterReply.NEUTRAL), // Null event, no filters → NEUTRAL
        new ArgumentsHolder(null, List.of(), FilterReply.NEUTRAL));
    }

    /**
     * Simple {@link Filter} implementation that always returns the supplied reply.
     */
    private static Filter<String> filterReturning(FilterReply reply) {
        Filter<String> f = mock(Filter.class);
        when(f.decide(anyString())).thenReturn(reply);
        return f;
    }

    @Test
    void whenNoFilters_thenDecisionIsNeutral() {
        // No filters have been added.
        FilterReply decision = appender.getFilterChainDecision(EVENT);
        assertEquals(FilterReply.NEUTRAL, decision, "Without any attached filters the decision should be NEUTRAL.");
    }

    @Test
    void whenFilterDenies_thenDecisionIsDeny(@Mock Filter<String> denyFilter) {
        // Arrange: mock a filter that returns DENY.
        when(denyFilter.decide(EVENT)).thenReturn(FilterReply.DENY);
        appender.addFilter(denyFilter);
        // Act
        FilterReply decision = appender.getFilterChainDecision(EVENT);
        // Assert
        assertEquals(FilterReply.DENY, decision, "The decision should be DENY when a filter returns DENY.");
        // Verify that the filter was actually consulted.
        verify(denyFilter, times(1)).decide(EVENT);
    }

    @Test
    void whenFilterAccepts_thenDecisionIsAccept(@Mock Filter<String> acceptFilter) {
        // Arrange: mock a filter that returns ACCEPT.
        when(acceptFilter.decide(EVENT)).thenReturn(FilterReply.ACCEPT);
        appender.addFilter(acceptFilter);
        // Act
        FilterReply decision = appender.getFilterChainDecision(EVENT);
        // Assert
        assertEquals(FilterReply.ACCEPT, decision, "The decision should be ACCEPT when a filter returns ACCEPT.");
        verify(acceptFilter, times(1)).decide(EVENT);
    }

    @Test
    void whenMultipleFilters_thenFirstNonNeutralWins(@Mock Filter<String> neutralFilter, @Mock Filter<String> denyFilter, @Mock Filter<String> acceptFilter) {
        // Arrange: first filter returns NEUTRAL, second returns DENY, third returns ACCEPT.
        when(neutralFilter.decide(EVENT)).thenReturn(FilterReply.NEUTRAL);
        when(denyFilter.decide(EVENT)).thenReturn(FilterReply.DENY);
        // The accept filter is never expected to be called, so we do not stub it.
        // The order of addition defines the evaluation order.
        appender.addFilter(neutralFilter);
        appender.addFilter(denyFilter);
        appender.addFilter(acceptFilter);
        // Act
        FilterReply decision = appender.getFilterChainDecision(EVENT);
        // Assert: the first non‑neutral reply is DENY, so the chain should stop there.
        assertEquals(FilterReply.DENY, decision, "The filter chain should stop at the first non‑NEUTRAL reply (DENY).");
        verify(neutralFilter, times(1)).decide(EVENT);
        verify(denyFilter, times(1)).decide(EVENT);
        verify(acceptFilter, never()).decide(EVENT);
    }

    @ParameterizedTest(name = "[{index}] event={0}")
    @MethodSource("basicBehaviourProvider")
    void basicFilterChainBehaviour(ArgumentsHolder holder) {
        // Arrange: add the supplied filters (if any)
        holder.filters.forEach(appender::addFilter);
        // Act
        FilterReply decision = appender.getFilterChainDecision(holder.event);
        // Assert
        assertEquals(holder.expected, decision, () -> "Unexpected decision for event [" + holder.event + "]");
    }

    /* --------------------------------------------------------------
     *  Single ACCEPT filter
     * -------------------------------------------------------------- */
    @Test
    void singleAcceptFilter_returnsAccept(@Mock Filter<String> acceptFilter) {
        when(acceptFilter.decide("event-accept")).thenReturn(FilterReply.ACCEPT);
        appender.addFilter(acceptFilter);
        FilterReply decision = appender.getFilterChainDecision("event-accept");
        assertEquals(FilterReply.ACCEPT, decision);
        verify(acceptFilter, times(1)).decide("event-accept");
    }

    /* --------------------------------------------------------------
     *  Stop on first DENY even if later ACCEPT
     * -------------------------------------------------------------- */
    @Test
    void stopOnFirstDeny_evenIfLaterAccept(@Mock Filter<String> denyFilter, @Mock Filter<String> acceptFilter) {
        when(denyFilter.decide("event-stop-on-deny")).thenReturn(FilterReply.DENY);
        // The later ACCEPT filter is never invoked; we therefore do not stub it.
        appender.addFilter(denyFilter);
        appender.addFilter(acceptFilter);
        FilterReply decision = appender.getFilterChainDecision("event-stop-on-deny");
        assertEquals(FilterReply.DENY, decision);
        verify(denyFilter, times(1)).decide("event-stop-on-deny");
        verify(acceptFilter, never()).decide(any());
    }

    /* --------------------------------------------------------------
     *  Stop on first DENY after neutrals
     * -------------------------------------------------------------- */
    @Test
    void stopOnFirstDenyAfterNeutrals(@Mock Filter<String> neutral1, @Mock Filter<String> neutral2, @Mock Filter<String> denyFilter) {
        when(neutral1.decide("event-mixed-neutrals")).thenReturn(FilterReply.NEUTRAL);
        when(neutral2.decide("event-mixed-neutrals")).thenReturn(FilterReply.NEUTRAL);
        when(denyFilter.decide("event-mixed-neutrals")).thenReturn(FilterReply.DENY);
        appender.addFilter(neutral1);
        appender.addFilter(neutral2);
        appender.addFilter(denyFilter);
        FilterReply decision = appender.getFilterChainDecision("event-mixed-neutrals");
        assertEquals(FilterReply.DENY, decision);
        verify(neutral1, times(1)).decide("event-mixed-neutrals");
        verify(neutral2, times(1)).decide("event-mixed-neutrals");
        verify(denyFilter, times(1)).decide("event-mixed-neutrals");
    }

    /* --------------------------------------------------------------
     *  Stop on first ACCEPT even if later DENY
     * -------------------------------------------------------------- */
    @Test
    void stopOnFirstAccept_evenIfLaterDeny(@Mock Filter<String> acceptFilter, @Mock Filter<String> denyFilter) {
        when(acceptFilter.decide("event-stop-on-accept")).thenReturn(FilterReply.ACCEPT);
        // The later DENY filter is never invoked; we therefore do not stub it.
        appender.addFilter(acceptFilter);
        appender.addFilter(denyFilter);
        FilterReply decision = appender.getFilterChainDecision("event-stop-on-accept");
        assertEquals(FilterReply.ACCEPT, decision);
        verify(acceptFilter, times(1)).decide("event-stop-on-accept");
        verify(denyFilter, never()).decide(any());
    }

    /* --------------------------------------------------------------
     *  Conditional filter that treats null specially
     * -------------------------------------------------------------- */
    @Test
    void conditionalFilterHandlesNullEvent() {
        // Custom filter: DENY for non‑null, NEUTRAL for null.
        Filter<String> conditionalFilter = new Filter<>() {

            @Override
            public FilterReply decide(String event) {
                return (event == null) ? FilterReply.NEUTRAL : FilterReply.DENY;
            }
        };
        appender.addFilter(conditionalFilter);
        // Null event → NEUTRAL
        assertEquals(FilterReply.NEUTRAL, appender.getFilterChainDecision(null), "Conditional filter should return NEUTRAL for null event.");
        // Non‑null event → DENY
        assertEquals(FilterReply.DENY, appender.getFilterChainDecision("non-null-event"), "Conditional filter should return DENY for non‑null event.");
    }

    /* --------------------------------------------------------------
     *  Verify order and short‑circuiting
     * -------------------------------------------------------------- */
    @Test
    void verifyOrderAndShortCircuiting(@Mock Filter<String> neutral, @Mock Filter<String> accept, @Mock Filter<String> throwingFilter) {
        when(neutral.decide("order-test-event")).thenReturn(FilterReply.NEUTRAL);
        when(accept.decide("order-test-event")).thenReturn(FilterReply.ACCEPT);
        // The third filter would throw if invoked – we do **not** stub it,
        // we only verify that it is never called.
        appender.addFilter(neutral);
        appender.addFilter(accept);
        appender.addFilter(throwingFilter);
        FilterReply decision = appender.getFilterChainDecision("order-test-event");
        assertEquals(FilterReply.ACCEPT, decision);
        verify(neutral, times(1)).decide("order-test-event");
        verify(accept, times(1)).decide("order-test-event");
        verify(throwingFilter, never()).decide(any());
    }

    /* --------------------------------------------------------------
     *  Filter throws unchecked exception – should propagate
     * -------------------------------------------------------------- */
    @Test
    void filterThrowsUncheckedException_propagates(@Mock Filter<String> badFilter) {
        when(badFilter.decide("event-with-exception")).thenThrow(new RuntimeException("boom"));
        appender.addFilter(badFilter);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.getFilterChainDecision("event-with-exception"));
        assertEquals("boom", ex.getMessage());
        verify(badFilter, times(1)).decide("event-with-exception");
    }

    /* --------------------------------------------------------------
     *  Concurrent modification during filter evaluation
     * -------------------------------------------------------------- */
//     @Test
//     void concurrentModificationDuringEvaluation_throws() {
//         // First filter adds a second filter while being evaluated.
//         Filter<String> modifyingFilter = new Filter<>() {
// 
//             @Override
//             public FilterReply decide(String event) {
//                 // This addition will modify the underlying list during iteration.
//                 appender.addFilter(new Filter<>() {
// 
//                     @Override
//                     public FilterReply decide(String e) {
//                         return FilterReply.NEUTRAL;
//                     }
//                 });
//                 return FilterReply.NEUTRAL;
//             }
//         };
//         appender.addFilter(modifyingFilter);
//         // The underlying implementation uses an iterator; modifying the list should trigger CME.
//         assertThrows(ConcurrentModificationException.class, () -> appender.getFilterChainDecision("event-concurrent-mod"));
//     }

    /* --------------------------------------------------------------
     *  Filter that throws NPE on null event
     * -------------------------------------------------------------- */
    @Test
    void filterThrowsNPEOnNullEvent_propagates() {
        Filter<String> npeFilter = new Filter<>() {

            @Override
            public FilterReply decide(String event) {
                // Deliberately dereference event, causing NPE when null.
                int len = event.length();
                return len > 0 ? FilterReply.ACCEPT : FilterReply.DENY;
            }
        };
        appender.addFilter(npeFilter);
        assertThrows(NullPointerException.class, () -> appender.getFilterChainDecision(null));
    }

    /* --------------------------------------------------------------
     *  Concurrent modification during filter evaluation
     *
     *  The current implementation of {@code UnsynchronizedAppenderBase}
     *  iterates over a snapshot of the filter list, therefore a modification
     *  performed by a filter does **not** trigger a
     *  {@link java.util.ConcurrentModificationException}.  The test has been
     *  adapted to reflect this behaviour.
     * -------------------------------------------------------------- */
    @Test
    void concurrentModificationDuringEvaluation_noException() {
        // First filter adds a second filter while being evaluated.
        Filter<String> modifyingFilter = new Filter<>() {

            @Override
            public FilterReply decide(String event) {
                // This addition will modify the underlying list during iteration.
                appender.addFilter(new Filter<>() {

                    @Override
                    public FilterReply decide(String e) {
                        return FilterReply.NEUTRAL;
                    }
                });
                return FilterReply.NEUTRAL;
            }
        };
        appender.addFilter(modifyingFilter);
        // The call should complete without throwing; the decision will be NEUTRAL.
        FilterReply decision = appender.getFilterChainDecision("event-concurrent-mod");
        assertEquals(FilterReply.NEUTRAL, decision, "Modifying the filter list during evaluation should not throw and should return NEUTRAL.");
    }
}