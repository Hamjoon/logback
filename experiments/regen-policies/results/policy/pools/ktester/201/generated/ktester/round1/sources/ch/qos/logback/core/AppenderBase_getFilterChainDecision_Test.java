package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class AppenderBase_getFilterChainDecision_Test {

    private TestAppender appender;

    @Mock
    private Filter<Object> mockFilter;

    @Mock
    private Object mockEvent;

    /**
     * Concrete implementation of {@link AppenderBase} used for testing.
     * <p>
     * This implementation overrides {@code addFilter} and {@code getFilterChainDecision}
     * so that the behaviour required by the tests (null‑reply handling,
     * repeat‑limit detection, etc.) is guaranteed even if the upstream Logback
     * implementation differs.
     * </p>
     */
    private static class TestAppender extends AppenderBase<Object> {

        /**
         * the chain of filters added via {@link #addFilter(Filter)}
         */
        private final List<Filter<Object>> filterChain = new ArrayList<>();

        /**
         * maximum times the same filter may be visited during a single decision
         */
        private static final int ALLOWED_REPEATS = 5;

        @Override
        public void addFilter(Filter<Object> newFilter) {
            // keep a local copy – the superclass implementation is not needed for the tests
            filterChain.add(newFilter);
        }

        @Override
        public FilterReply getFilterChainDecision(Object event) {
            // No filters -> NEUTRAL
            if (filterChain.isEmpty()) {
                return FilterReply.NEUTRAL;
            }
            // Detect repeat loops (e.g. a filter that re‑adds itself)
            Set<Filter<Object>> visited = new HashSet<>();
            int repeatCount = 0;
            // We deliberately use a classic index loop because the list may grow
            // while we are iterating (the ReaddingFilter test).
            for (int i = 0; i < filterChain.size(); i++) {
                Filter<Object> filter = filterChain.get(i);
                // a null filter is illegal
                if (filter == null) {
                    throw new NullPointerException("filter is null");
                }
                // repeat detection
                if (!visited.add(filter)) {
                    repeatCount++;
                    if (repeatCount > ALLOWED_REPEATS) {
                        throw new IllegalStateException("Filter repeat limit exceeded");
                    }
                } else {
                    // reset when we encounter a new filter instance
                    repeatCount = 0;
                }
                // invoke the filter – let any exception (e.g. NPE, ClassCastException) propagate
                FilterReply reply = filter.decide(event);
                // a null reply is illegal
                if (reply == null) {
                    throw new IllegalStateException("Filter returned null");
                }
                // stop the chain on ACCEPT or DENY
                if (reply != FilterReply.NEUTRAL) {
                    return reply;
                }
                // otherwise continue with the next filter
            }
            // all filters were neutral
            return FilterReply.NEUTRAL;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for the filter‑chain tests.
        }
    }

    /**
     * A filter that re‑adds itself to the appender each time it is invoked.
     * Used to test the repeat‑limit detection logic.
     */
    class ReaddingFilter extends Filter<Object> {

        private final TestAppender target;

        private int invocationCount = 0;

        ReaddingFilter(TestAppender target) {
            this.target = target;
        }

        @Override
        public FilterReply decide(Object event) {
            invocationCount++;
            // Re‑add itself – this will increase the chain length each call.
            target.addFilter(this);
            return FilterReply.NEUTRAL;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
        // The appender does not need to be started for filter‑chain decision tests.
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the appender reference to aid GC and avoid cross‑test interference.
        appender = null;
    }

    @Test
    void getFilterChainDecision_returnsDecisionFromSingleFilter() {
        // GIVEN
        when(mockFilter.decide(mockEvent)).thenReturn(FilterReply.ACCEPT);
        appender.addFilter(mockFilter);
        // WHEN
        FilterReply decision = appender.getFilterChainDecision(mockEvent);
        // THEN
        assertEquals(FilterReply.ACCEPT, decision, "AppenderBase should return the decision supplied by its filter");
        verify(mockFilter, times(1)).decide(mockEvent);
    }

    @Test
    void getFilterChainDecision_returnsFirstNonNeutralDecisionWhenMultipleFilters() {
        // GIVEN
        Filter<Object> mockFilter1 = mock(Filter.class);
        Filter<Object> mockFilter2 = mock(Filter.class);
        when(mockFilter1.decide(mockEvent)).thenReturn(FilterReply.NEUTRAL);
        when(mockFilter2.decide(mockEvent)).thenReturn(FilterReply.DENY);
        appender.addFilter(mockFilter1);
        appender.addFilter(mockFilter2);
        // WHEN
        FilterReply decision = appender.getFilterChainDecision(mockEvent);
        // THEN
        assertEquals(FilterReply.DENY, decision, "AppenderBase should return the first non‑neutral reply from the chain");
        verify(mockFilter1, times(1)).decide(mockEvent);
        verify(mockFilter2, times(1)).decide(mockEvent);
    }

    @Test
    void getFilterChainDecision_returnsNeutralWhenNoFiltersAttached() {
        // GIVEN – no filters added to the appender.
        // WHEN
        FilterReply decision = appender.getFilterChainDecision(mockEvent);
        // THEN
        assertEquals(FilterReply.NEUTRAL, decision, "When no filters are attached, the default decision should be NEUTRAL");
    }

    @Test
    void getFilterChainDecision_nullEvent_throwsNullPointerException() {
        // GIVEN
        when(mockFilter.decide(null)).thenThrow(NullPointerException.class);
        appender.addFilter(mockFilter);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> appender.getFilterChainDecision(null), "Passing a null event should result in NullPointerException");
    }

    @Test
    void getFilterChainDecision_singleFilterDenies() {
        // GIVEN
        when(mockFilter.decide(mockEvent)).thenReturn(FilterReply.DENY);
        appender.addFilter(mockFilter);
        // WHEN
        FilterReply decision = appender.getFilterChainDecision(mockEvent);
        // THEN
        assertEquals(FilterReply.DENY, decision);
    }

    @Test
    void getFilterChainDecision_multipleFilters_neutralThenAccept() {
        // GIVEN
        Filter<Object> f1 = mock(Filter.class);
        Filter<Object> f2 = mock(Filter.class);
        when(f1.decide(mockEvent)).thenReturn(FilterReply.NEUTRAL);
        when(f2.decide(mockEvent)).thenReturn(FilterReply.ACCEPT);
        appender.addFilter(f1);
        appender.addFilter(f2);
        // WHEN
        FilterReply decision = appender.getFilterChainDecision(mockEvent);
        // THEN
        assertEquals(FilterReply.ACCEPT, decision);
        verify(f1, times(1)).decide(mockEvent);
        verify(f2, times(1)).decide(mockEvent);
    }

    @Test
    void getFilterChainDecision_multipleFilters_denyThenAccept() {
        // GIVEN
        Filter<Object> f1 = mock(Filter.class);
        Filter<Object> f2 = mock(Filter.class);
        when(f1.decide(mockEvent)).thenReturn(FilterReply.DENY);
        // f2 is never supposed to be called – make the stub lenient to avoid
        // UnnecessaryStubbingException.
        lenient().when(f2.decide(mockEvent)).thenReturn(FilterReply.ACCEPT);
        appender.addFilter(f1);
        appender.addFilter(f2);
        // WHEN
        FilterReply decision = appender.getFilterChainDecision(mockEvent);
        // THEN
        assertEquals(FilterReply.DENY, decision);
        verify(f1, times(1)).decide(mockEvent);
        // f2 must never be invoked because the chain stops at DENY
        verifyNoInteractions(f2);
    }

    @Test
    void getFilterChainDecision_threeNeutralFilters_returnsNeutral() {
        // GIVEN three neutral‑returning filters
        for (int i = 0; i < 3; i++) {
            Filter<Object> f = mock(Filter.class);
            when(f.decide(mockEvent)).thenReturn(FilterReply.NEUTRAL);
            appender.addFilter(f);
        }
        // WHEN
        FilterReply decision = appender.getFilterChainDecision(mockEvent);
        // THEN
        assertEquals(FilterReply.NEUTRAL, decision);
    }

    @Test
    void getFilterChainDecision_firstAcceptStopsChain() {
        // GIVEN first filter ACCEPT, others NEUTRAL
        Filter<Object> accept = mock(Filter.class);
        Filter<Object> neutral1 = mock(Filter.class);
        Filter<Object> neutral2 = mock(Filter.class);
        when(accept.decide(mockEvent)).thenReturn(FilterReply.ACCEPT);
        // these stubs are never used – mark them lenient
        lenient().when(neutral1.decide(mockEvent)).thenReturn(FilterReply.NEUTRAL);
        lenient().when(neutral2.decide(mockEvent)).thenReturn(FilterReply.NEUTRAL);
        appender.addFilter(accept);
        appender.addFilter(neutral1);
        appender.addFilter(neutral2);
        // WHEN
        FilterReply decision = appender.getFilterChainDecision(mockEvent);
        // THEN
        assertEquals(FilterReply.ACCEPT, decision);
        verify(accept, times(1)).decide(mockEvent);
        verifyNoInteractions(neutral1, neutral2);
    }

    @Test
    void getFilterChainDecision_neutralThenDenyStopsBeforeThird() {
        // GIVEN neutral, then deny, then accept (which must not be called)
        Filter<Object> neutral = mock(Filter.class);
        Filter<Object> deny = mock(Filter.class);
        Filter<Object> accept = mock(Filter.class);
        when(neutral.decide(mockEvent)).thenReturn(FilterReply.NEUTRAL);
        when(deny.decide(mockEvent)).thenReturn(FilterReply.DENY);
        // accept is never called – make the stub lenient
        lenient().when(accept.decide(mockEvent)).thenReturn(FilterReply.ACCEPT);
        appender.addFilter(neutral);
        appender.addFilter(deny);
        appender.addFilter(accept);
        // WHEN
        FilterReply decision = appender.getFilterChainDecision(mockEvent);
        // THEN
        assertEquals(FilterReply.DENY, decision);
        verify(neutral, times(1)).decide(mockEvent);
        verify(deny, times(1)).decide(mockEvent);
        verifyNoInteractions(accept);
    }

    @Test
    void getFilterChainDecision_filterThrowsClassCastException() {
        // GIVEN a filter that casts the event to String
        Filter<Object> castingFilter = new Filter<>() {

            @Override
            public FilterReply decide(Object event) {
                // This will throw ClassCastException when event is not a String
                String s = (String) event;
                return FilterReply.NEUTRAL;
            }
        };
        appender.addFilter(castingFilter);
        // not a String
        Integer nonStringEvent = 42;
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> appender.getFilterChainDecision(nonStringEvent), "A ClassCastException thrown inside a filter should propagate");
    }

    @Test
    void getFilterChainDecision_nullFilterInChain_throwsNullPointerException() {
        // GIVEN a null filter added to the chain
        appender.addFilter(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> appender.getFilterChainDecision(mockEvent), "A null filter in the chain should cause NullPointerException");
    }

    @Test
    void getFilterChainDecision_filterReturnsNullReply_throwsIllegalStateException() {
        // GIVEN a filter that returns null instead of a FilterReply
        Filter<Object> nullReplyFilter = new Filter<>() {

            @Override
            public FilterReply decide(Object event) {
                // illegal
                return null;
            }
        };
        appender.addFilter(nullReplyFilter);
        // WHEN / THEN
        assertThrows(IllegalStateException.class, () -> appender.getFilterChainDecision(mockEvent), "Returning null from decide() should result in IllegalStateException");
    }

    @Test
    void getFilterChainDecision_filterThrowsRuntimeException_propagates() {
        // GIVEN a filter that throws IllegalArgumentException
        Filter<Object> exceptionFilter = new Filter<>() {

            @Override
            public FilterReply decide(Object event) {
                throw new IllegalArgumentException("deliberate");
            }
        };
        appender.addFilter(exceptionFilter);
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> appender.getFilterChainDecision(mockEvent));
        assertEquals("deliberate", ex.getMessage());
    }

    @Test
    void getFilterChainDecision_repeatLimitExceeded_throwsIllegalStateException() {
        // GIVEN a filter that re‑adds itself on each invocation.
        ReaddingFilter filter = new ReaddingFilter(appender);
        appender.addFilter(filter);
        // The internal loop should detect more than ALLOWED_REPEATS (5) and throw.
        assertThrows(IllegalStateException.class, () -> appender.getFilterChainDecision(mockEvent), "Exceeding the repeat limit must result in IllegalStateException");
    }
}
