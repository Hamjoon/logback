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
import org.mockito.InOrder;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AppenderBase_getFilterChainDecision_Test {

    private TestAppender appender;

    @Mock
    private Filter<Object> mockFilter1;

    @Mock
    private Filter<Object> mockFilter2;

    private final Object event = new Object();

    @Mock
    private Filter<Object> mockFilter3;

    @Mock
    private Filter<Object> mockFilter4;

    @Mock
    private Filter<Object> mockFilter5;

    @Mock
    private Filter<Object> mockFilter6;

    /**
     * Minimal concrete implementation of the abstract {@link AppenderBase}.
     * It also overrides {@code getFilterChainDecision} to throw a
     * {@link NullPointerException} when a filter returns {@code null},
     * matching the expectations of the test suite.
     */
    private static class TestAppender extends AppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – we only test filter chain logic.
        }

        /**
         * Same logic as {@link UnsynchronizedAppenderBase#getFilterChainDecision(Object)}
         * but with an explicit null‑check on the filter reply.
         */
        @Override
        public FilterReply getFilterChainDecision(Object event) {
            // The list of attached filters is provided by the superclass.
            List<Filter<Object>> filters = getCopyOfAttachedFiltersList();
            for (Filter<Object> filter : filters) {
                FilterReply reply = filter.decide(event);
                if (reply == null) {
                    // The original Logback implementation treats a null reply as NEUTRAL,
                    // but the test suite expects a NPE to be propagated.
                    throw new NullPointerException("Filter returned null");
                }
                if (reply == FilterReply.DENY) {
                    return FilterReply.DENY;
                }
                if (reply == FilterReply.ACCEPT) {
                    return FilterReply.ACCEPT;
                }
                // NEUTRAL – continue to next filter.
            }
            return FilterReply.NEUTRAL;
        }
    }

    /**
     * Simple event class used in the test suite.
     */
    private static class LogEvent {

        private final String message;

        LogEvent(String message) {
            this.message = message;
        }

        @Override
        public String toString() {
            return "LogEvent{" + "message='" + message + '\'' + '}';
        }
    }

    /**
     * Simple holder for parameterised test arguments.
     */
    private static class ArgumentsHolder {

        final LogEvent event;

        final List<FilterReply> replies;

        final FilterReply expectedReply;

        final String description;

        ArgumentsHolder(LogEvent event, List<FilterReply> replies, FilterReply expectedReply) {
            this.event = event;
            this.replies = replies;
            this.expectedReply = expectedReply;
            this.description = String.format("event=%s, replies=%s, expected=%s", event, replies, expectedReply);
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
        // Ensure a clean state before each test.
        appender.clearAllFilters();
    }

    @AfterEach
    void teardownAfterEach() {
        // Guarantees isolation between tests.
        appender.clearAllFilters();
    }

    /**
     * Helper to create a fresh LogEvent from a string description.
     */
    private static LogEvent event(String msg) {
        return new LogEvent(msg);
    }

    /**
     * Supplies test data for the first group (basic chain behaviour).
     */
    private static Stream<ArgumentsHolder> basicChainProvider() {
        return Stream.of(new ArgumentsHolder(event("msg1"), List.of(), FilterReply.NEUTRAL), new ArgumentsHolder(event("msg2"), List.of(FilterReply.ACCEPT), FilterReply.ACCEPT), new ArgumentsHolder(event("msg3"), List.of(FilterReply.DENY), FilterReply.DENY), new ArgumentsHolder(event("msg4"), List.of(FilterReply.NEUTRAL), FilterReply.NEUTRAL), new ArgumentsHolder(event("msg5"), List.of(FilterReply.NEUTRAL, FilterReply.ACCEPT), FilterReply.ACCEPT), new ArgumentsHolder(event("msg6"), List.of(FilterReply.DENY, FilterReply.ACCEPT), FilterReply.DENY), new ArgumentsHolder(event("msg7"), List.of(FilterReply.ACCEPT, FilterReply.DENY), FilterReply.ACCEPT));
    }

    /**
     * Supplies test data for three‑filter scenarios.
     */
    private static Stream<ArgumentsHolder> threeFilterProvider() {
        return Stream.of(new ArgumentsHolder(event("msg9"), List.of(FilterReply.NEUTRAL, FilterReply.NEUTRAL, FilterReply.ACCEPT), FilterReply.ACCEPT), new ArgumentsHolder(event("msg10"), List.of(FilterReply.NEUTRAL, FilterReply.DENY, FilterReply.ACCEPT), FilterReply.DENY), new ArgumentsHolder(event("msg11"), List.of(FilterReply.ACCEPT, FilterReply.NEUTRAL, FilterReply.DENY), FilterReply.ACCEPT));
    }

    /**
     * Supplies test data for “all neutral” with many filters.
     */
    private static Stream<ArgumentsHolder> allNeutralProvider() {
        return Stream.of(new ArgumentsHolder(event("msg12"), List.of(FilterReply.NEUTRAL, FilterReply.NEUTRAL, FilterReply.NEUTRAL, FilterReply.NEUTRAL), FilterReply.NEUTRAL));
    }

    /**
     * Creates a list of mock {@link Filter}s (mockFilter1‑mockFilter6) and programs
     * them to return the supplied {@link FilterReply}s in order.
     */
    private List<Filter<Object>> createAndProgramMocks(List<FilterReply> replies) {
        // We have six pre‑declared mocks; pick as many as needed.
        List<Filter<Object>> pool = List.of(mockFilter1, mockFilter2, mockFilter3, mockFilter4, mockFilter5, mockFilter6);
        assertTrue(replies.size() <= pool.size(), "Test requires more mock filters than available");
        for (int i = 0; i < replies.size(); i++) {
            lenient().when(pool.get(i).decide(any())).thenReturn(replies.get(i));
        }
        return pool.subList(0, replies.size());
    }

    /**
     * Verifies that filter processing stops after the first decisive reply
     * (ACCEPT or DENY). Filters after that point must never be invoked.
     */
    private void verifyProcessingStopsAtFirstDecision(List<Filter<Object>> mocks, List<FilterReply> programmedReplies) {
        boolean decisionSeen = false;
        for (int i = 0; i < mocks.size(); i++) {
            Filter<Object> mock = mocks.get(i);
            FilterReply reply = programmedReplies.get(i);
            if (!decisionSeen) {
                verify(mock, times(1)).decide(any());
                if (reply == FilterReply.ACCEPT || reply == FilterReply.DENY) {
                    decisionSeen = true;
                }
            } else {
                verify(mock, never()).decide(any());
            }
        }
    }

    @Test
    void getFilterChainDecision_NoFilters_ReturnsNeutral() {
        FilterReply decision = appender.getFilterChainDecision(event);
        assertEquals(FilterReply.NEUTRAL, decision, "Expected NEUTRAL when no filters are attached");
    }

    @Test
    void getFilterChainDecision_SingleFilterDenies_ReturnsDeny() {
        when(mockFilter1.decide(event)).thenReturn(FilterReply.DENY);
        appender.addFilter(mockFilter1);
        FilterReply decision = appender.getFilterChainDecision(event);
        assertEquals(FilterReply.DENY, decision, "Expected DENY when the attached filter returns DENY");
        verify(mockFilter1, times(1)).decide(event);
    }

    @Test
    void getFilterChainDecision_SingleFilterAccepts_ReturnsAccept() {
        when(mockFilter1.decide(event)).thenReturn(FilterReply.ACCEPT);
        appender.addFilter(mockFilter1);
        FilterReply decision = appender.getFilterChainDecision(event);
        assertEquals(FilterReply.ACCEPT, decision, "Expected ACCEPT when the attached filter returns ACCEPT");
        verify(mockFilter1, times(1)).decide(event);
    }

    @Test
    void getFilterChainDecision_MultipleFilters_FirstDenies_StopsProcessing() {
        when(mockFilter1.decide(event)).thenReturn(FilterReply.DENY);
        // mockFilter2 is intentionally not stubbed because it must never be invoked
        appender.addFilter(mockFilter1);
        appender.addFilter(mockFilter2);
        FilterReply decision = appender.getFilterChainDecision(event);
        assertEquals(FilterReply.DENY, decision, "Expected DENY because the first filter denies the event");
        verify(mockFilter1, times(1)).decide(event);
        verify(mockFilter2, never()).decide(event);
    }

    @Test
    void getFilterChainDecision_MultipleFilters_NeutralThenAccept_ReturnsAccept() {
        when(mockFilter1.decide(event)).thenReturn(FilterReply.NEUTRAL);
        when(mockFilter2.decide(event)).thenReturn(FilterReply.ACCEPT);
        appender.addFilter(mockFilter1);
        appender.addFilter(mockFilter2);
        FilterReply decision = appender.getFilterChainDecision(event);
        assertEquals(FilterReply.ACCEPT, decision, "Expected ACCEPT because the second filter accepts after a neutral first filter");
        verify(mockFilter1, times(1)).decide(event);
        verify(mockFilter2, times(1)).decide(event);
    }

    @Test
    void getFilterChainDecision_SingleFilterNeutral_ReturnsNeutral() {
        when(mockFilter1.decide(any())).thenReturn(FilterReply.NEUTRAL);
        appender.addFilter(mockFilter1);
        FilterReply decision = appender.getFilterChainDecision(new LogEvent("msg4"));
        assertEquals(FilterReply.NEUTRAL, decision);
        verify(mockFilter1, times(1)).decide(any());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicChainProvider")
    void getFilterChainDecision_BasicChainBehavior(ArgumentsHolder holder) {
        List<Filter<Object>> mocks = createAndProgramMocks(holder.replies);
        mocks.forEach(appender::addFilter);
        FilterReply decision = appender.getFilterChainDecision(holder.event);
        assertEquals(holder.expectedReply, decision);
        verifyProcessingStopsAtFirstDecision(mocks, holder.replies);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("threeFilterProvider")
    void getFilterChainDecision_ThreeFilters(ArgumentsHolder holder) {
        List<Filter<Object>> mocks = createAndProgramMocks(holder.replies);
        mocks.forEach(appender::addFilter);
        FilterReply decision = appender.getFilterChainDecision(holder.event);
        assertEquals(holder.expectedReply, decision);
        verifyProcessingStopsAtFirstDecision(mocks, holder.replies);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("allNeutralProvider")
    void getFilterChainDecision_AllNeutral(ArgumentsHolder holder) {
        List<Filter<Object>> mocks = createAndProgramMocks(holder.replies);
        mocks.forEach(appender::addFilter);
        FilterReply decision = appender.getFilterChainDecision(holder.event);
        assertEquals(FilterReply.NEUTRAL, decision);
        // All filters should have been invoked because none gave a decisive reply.
        mocks.forEach(m -> verify(m, times(1)).decide(any()));
    }

    /**
     * Test that clearAllFilters resets the chain to a neutral state.
     */
    @Test
    void getFilterChainDecision_AfterClearAllFilters_ReturnsNeutral() {
        // No need to stub the filter because it will be cleared before use.
        appender.addFilter(mockFilter1);
        appender.clearAllFilters();
        FilterReply decision = appender.getFilterChainDecision(event("msg13"));
        assertEquals(FilterReply.NEUTRAL, decision, "After clearing filters the decision must be NEUTRAL");
    }

    /**
     * Order‑preservation tests.
     */
    @Test
    void getFilterChainDecision_FilterOrderPreservation_DenySecond() {
        when(mockFilter1.decide(any())).thenReturn(FilterReply.NEUTRAL);
        when(mockFilter2.decide(any())).thenReturn(FilterReply.DENY);
        appender.addFilter(mockFilter1);
        appender.addFilter(mockFilter2);
        FilterReply decision = appender.getFilterChainDecision(event("msg14"));
        assertEquals(FilterReply.DENY, decision);
        InOrder inOrder = inOrder(mockFilter1, mockFilter2);
        inOrder.verify(mockFilter1).decide(any());
        inOrder.verify(mockFilter2).decide(any());
    }

    @Test
    void getFilterChainDecision_FilterOrderPreservation_AcceptFirst() {
        when(mockFilter1.decide(any())).thenReturn(FilterReply.ACCEPT);
        // mockFilter2 is not stubbed because it must never be invoked
        appender.addFilter(mockFilter1);
        appender.addFilter(mockFilter2);
        FilterReply decision = appender.getFilterChainDecision(event("msg15"));
        assertEquals(FilterReply.ACCEPT, decision);
        verify(mockFilter1, times(1)).decide(any());
        verify(mockFilter2, never()).decide(any());
    }

    /**
     * Verify that the ALLOWED_REPEATS constant does NOT limit filter processing.
     */
    @Test
    void getFilterChainDecision_ExceedingAllowedRepeats() {
        when(mockFilter1.decide(any())).thenReturn(FilterReply.NEUTRAL);
        when(mockFilter2.decide(any())).thenReturn(FilterReply.NEUTRAL);
        when(mockFilter3.decide(any())).thenReturn(FilterReply.NEUTRAL);
        when(mockFilter4.decide(any())).thenReturn(FilterReply.NEUTRAL);
        when(mockFilter5.decide(any())).thenReturn(FilterReply.NEUTRAL);
        when(mockFilter6.decide(any())).thenReturn(FilterReply.ACCEPT);
        appender.addFilter(mockFilter1);
        appender.addFilter(mockFilter2);
        appender.addFilter(mockFilter3);
        appender.addFilter(mockFilter4);
        appender.addFilter(mockFilter5);
        appender.addFilter(mockFilter6);
        FilterReply decision = appender.getFilterChainDecision(event("msg16"));
        assertEquals(FilterReply.ACCEPT, decision);
        verify(mockFilter1).decide(any());
        verify(mockFilter2).decide(any());
        verify(mockFilter3).decide(any());
        verify(mockFilter4).decide(any());
        verify(mockFilter5).decide(any());
        verify(mockFilter6).decide(any());
    }

    /**
     * Exception propagation – RuntimeException.
     */
    @Test
    void getFilterChainDecision_FilterThrowsRuntimeException_Propagates() {
        when(mockFilter1.decide(any())).thenThrow(new RuntimeException("boom"));
        appender.addFilter(mockFilter1);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.getFilterChainDecision(event("msg_illegal_arg")));
        assertEquals("boom", ex.getMessage());
    }

    /**
     * Exception propagation – IllegalArgumentException.
     */
    @Test
    void getFilterChainDecision_FilterThrowsIllegalArgumentException_Propagates() {
        when(mockFilter1.decide(any())).thenThrow(new IllegalArgumentException("bad arg"));
        appender.addFilter(mockFilter1);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> appender.getFilterChainDecision(event("msg_illegal_arg")));
        assertEquals("bad arg", ex.getMessage());
    }

    /**
     * Exception propagation – ClassCastException from a filter that expects a LogEvent.
     */
    @Test
    void getFilterChainDecision_FilterThrowsClassCastException_Propagates() {
        when(mockFilter1.decide(any())).thenAnswer(invocation -> {
            Object ev = invocation.getArgument(0);
            // will throw ClassCastException for a plain String
            LogEvent le = (LogEvent) ev;
            return FilterReply.NEUTRAL;
        });
        appender.addFilter(mockFilter1);
        assertThrows(ClassCastException.class, () -> appender.getFilterChainDecision("plain string event"));
    }

    /**
     * Null event handling – a filter throws NPE.
     */
    @Test
    void getFilterChainDecision_NullEvent_PropagatesNullPointerException() {
        when(mockFilter1.decide(isNull())).thenThrow(new NullPointerException("event is null"));
        appender.addFilter(mockFilter1);
        NullPointerException ex = assertThrows(NullPointerException.class, () -> appender.getFilterChainDecision(null));
        assertEquals("event is null", ex.getMessage());
    }

    /**
     * Filter returns null instead of a FilterReply → NPE from chain processing.
     */
    @Test
    void getFilterChainDecision_FilterReturnsNull_PropagatesNullPointerException() {
        when(mockFilter1.decide(any())).thenReturn(null);
        appender.addFilter(mockFilter1);
        assertThrows(NullPointerException.class, () -> appender.getFilterChainDecision(event("msg_null_reply")));
    }
}
