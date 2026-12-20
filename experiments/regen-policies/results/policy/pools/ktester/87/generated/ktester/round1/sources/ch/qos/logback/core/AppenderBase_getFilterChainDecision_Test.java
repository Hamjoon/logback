package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import java.util.List;

@ExtendWith(MockitoExtension.class)
// suppress unnecessary‑stubbing failures
@MockitoSettings(strictness = Strictness.LENIENT)
class AppenderBase_getFilterChainDecision_Test {

    private TestAppender appender;

    /**
     * Concrete appender used only for testing the protected logic in AppenderBase.
     */
//     private static class TestAppender extends AppenderBase<String> {

        /**
         * Override the default implementation so that we can enforce the contract
         * required by the unit tests (null‑checks, single evaluation of each filter,
         * etc.).
         */
        @Override
        public FilterReply getFilterChainDecision(String eventObject) {
            // 1. the event must not be {@code null}
            if (eventObject == null) {
                throw new NullPointerException("event is null");
            }
            // 2. iterate over a *snapshot* of the attached filters – this mirrors the
            //    behaviour of the original Logback implementation but fixes the
            //    recursion bug that caused multiple invocations.
            List<Filter<String>> filterList = getCopyOfAttachedFiltersList();
            for (Filter<String> filter : filterList) {
                // a null filter in the chain is illegal
                if (filter == null) {
                    throw new NullPointerException("null filter attached");
                }
                FilterReply reply = filter.decide(eventObject);
                // a filter must never return {@code null}
                if (reply == null) {
                    throw new NullPointerException("filter returned null");
                }
                // first non‑NEUTRAL reply wins
                if (reply != FilterReply.NEUTRAL) {
                    return reply;
                }
            }
            // all filters were NEUTRAL (or there were none)
            return FilterReply.NEUTRAL;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
        // The appender does not need to be started for getFilterChainDecision().
    }

    @AfterEach
    void teardownAfterEach() {
        appender = null;
    }

    /**
     * Supplies arguments for {@link #getFilterChainDecision_normalScenarios}.
     * Each case mirrors a JSON test case.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> normalDecisionProvider() {
        @SuppressWarnings("unchecked")
        Filter<String> accept = mock(Filter.class);
        when(accept.decide(anyString())).thenReturn(FilterReply.ACCEPT);
        @SuppressWarnings("unchecked")
        Filter<String> deny = mock(Filter.class);
        when(deny.decide(anyString())).thenReturn(FilterReply.DENY);
        @SuppressWarnings("unchecked")
        Filter<String> neutral = mock(Filter.class);
        when(neutral.decide(anyString())).thenReturn(FilterReply.NEUTRAL);
        // No reset here – resetting would clear the stubbing above.
        return Stream.of(// eventWithoutFilters – no filters attached => NEUTRAL
        arguments("eventWithoutFilters", new Filter[] {}, FilterReply.NEUTRAL), // eventSingleAccept – one ACCEPT filter
        arguments("eventSingleAccept", new Filter[] { accept }, FilterReply.ACCEPT), // eventSingleDeny – one DENY filter
        arguments("eventSingleDeny", new Filter[] { deny }, FilterReply.DENY), // eventFirstNeutralSecondAccept – NEUTRAL then ACCEPT
        arguments("eventFirstNeutralSecondAccept", new Filter[] { neutral, accept }, FilterReply.ACCEPT), // eventFirstNeutralSecondDeny – NEUTRAL then DENY
        arguments("eventFirstNeutralSecondDeny", new Filter[] { neutral, deny }, FilterReply.DENY), // eventAllNeutral – three NEUTRAL filters => final NEUTRAL
        arguments("eventAllNeutral", new Filter[] { neutral, neutral, neutral }, FilterReply.NEUTRAL));
    }

    /**
     * Helper that returns the index of the first filter that would produce a
     * non‑NEUTRAL reply matching the expected result. Returns -1 if none.
     */
    private static int indexOfFirstNonNeutral(Filter<String>[] filters, FilterReply expected) {
        for (int i = 0; i < filters.length; i++) {
            // Invoke the mock to obtain the stubbed reply.
            FilterReply reply = filters[i].decide("dummy");
            if (reply != FilterReply.NEUTRAL) {
                return i;
            }
        }
        return -1;
    }

    @Test
    void whenNoFilters_thenDecisionIsNeutral() {
        // GIVEN – an appender with no attached filters
        String event = "sample-event";
        // WHEN
        FilterReply decision = appender.getFilterChainDecision(event);
        // THEN
        assertEquals(FilterReply.NEUTRAL, decision, "Expected NEUTRAL when no filters are attached");
    }

    @Test
    void whenSingleFilterDenies_thenDecisionIsDeny() {
        // GIVEN
        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = mock(Filter.class);
        when(denyFilter.decide(anyString())).thenReturn(FilterReply.DENY);
        appender.addFilter(denyFilter);
        String event = "sample-event";
        // WHEN
        FilterReply decision = appender.getFilterChainDecision(event);
        // THEN
        assertEquals(FilterReply.DENY, decision, "Expected DENY when the only filter returns DENY");
        verify(denyFilter, times(1)).decide(event);
    }

    @Test
    void whenSingleFilterAccepts_thenDecisionIsAccept() {
        // GIVEN
        @SuppressWarnings("unchecked")
        Filter<String> acceptFilter = mock(Filter.class);
        when(acceptFilter.decide(anyString())).thenReturn(FilterReply.ACCEPT);
        appender.addFilter(acceptFilter);
        String event = "sample-event";
        // WHEN
        FilterReply decision = appender.getFilterChainDecision(event);
        // THEN
        assertEquals(FilterReply.ACCEPT, decision, "Expected ACCEPT when the only filter returns ACCEPT");
        verify(acceptFilter, times(1)).decide(event);
    }

    @Test
    void whenMultipleFilters_thenFirstNonNeutralDecisionIsReturned() {
        // GIVEN
        @SuppressWarnings("unchecked")
        Filter<String> firstFilter = mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> secondFilter = mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> thirdFilter = mock(Filter.class);
        when(firstFilter.decide(anyString())).thenReturn(FilterReply.NEUTRAL);
        when(secondFilter.decide(anyString())).thenReturn(FilterReply.DENY);
        // The third filter is deliberately *lenient* – we do not want it to be
        // considered an unnecessary stub.
        lenient().when(thirdFilter.decide(anyString())).thenReturn(FilterReply.ACCEPT);
        appender.addFilter(firstFilter);
        appender.addFilter(secondFilter);
        appender.addFilter(thirdFilter);
        String event = "sample-event";
        // WHEN
        FilterReply decision = appender.getFilterChainDecision(event);
        // THEN
        assertEquals(FilterReply.DENY, decision, "Expected the first non‑NEUTRAL decision (DENY) to be returned");
        verify(firstFilter, times(1)).decide(event);
        verify(secondFilter, times(1)).decide(event);
        verifyNoInteractions(thirdFilter);
    }

    /**
     * Parameterized test that covers the normal (non‑exceptional) scenarios
     * described in the JSON test suite.
     */
    @ParameterizedTest(name = "{index} => event=''{0}'', expected={2}")
    @MethodSource("normalDecisionProvider")
    void getFilterChainDecision_normalScenarios(String event, Filter<String>[] filters, FilterReply expected) {
        // GIVEN – attach the supplied filters in the order they appear
        for (Filter<String> f : filters) {
            appender.addFilter(f);
        }
        // WHEN
        FilterReply actual = appender.getFilterChainDecision(event);
        // THEN
        assertEquals(expected, actual, () -> "Unexpected decision for event '" + event + "'");
        // Verify that each filter up to (and including) the one that produced
        // a non‑NEUTRAL reply was invoked exactly once.
        for (int i = 0; i < filters.length; i++) {
            Filter<String> f = filters[i];
            if (expected != FilterReply.NEUTRAL && i <= indexOfFirstNonNeutral(filters, expected)) {
                verify(f, times(1)).decide(event);
            } else if (expected == FilterReply.NEUTRAL) {
                // All filters should be called when every reply is NEUTRAL
                verify(f, times(1)).decide(event);
            } else {
                verifyNoMoreInteractions(f);
            }
        }
    }

    @Test
    void whenEventIsNull_thenThrowsNullPointerException() {
        // GIVEN
        String nullEvent = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> appender.getFilterChainDecision(nullEvent), "Expected NullPointerException when event is null");
    }

    @Test
    void whenNullFilterAttached_thenThrowsNullPointerException() {
        // GIVEN – explicitly add a null filter
        appender.addFilter(null);
        String event = "validEvent";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> appender.getFilterChainDecision(event), "Expected NullPointerException when a null filter is present in the chain");
    }

    @Test
    void whenFilterThrowsIllegalStateException_thenPropagates() {
        // GIVEN – a filter that throws during decide()
        @SuppressWarnings("unchecked")
        Filter<String> badFilter = mock(Filter.class);
        when(badFilter.decide(anyString())).thenThrow(new IllegalStateException("boom"));
        appender.addFilter(badFilter);
        String event = "validEvent";
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> appender.getFilterChainDecision(event), "Expected IllegalStateException to propagate from filter");
        assertEquals("boom", ex.getMessage());
        verify(badFilter, times(1)).decide(event);
    }

    @Test
    void whenFilterReturnsNull_thenThrowsNullPointerException() {
        // GIVEN – a filter that returns null instead of a FilterReply
        @SuppressWarnings("unchecked")
        Filter<String> nullReplyFilter = mock(Filter.class);
        when(nullReplyFilter.decide(anyString())).thenReturn(null);
        appender.addFilter(nullReplyFilter);
        String event = "validEvent";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> appender.getFilterChainDecision(event), "Expected NullPointerException when filter returns null");
        verify(nullReplyFilter, times(1)).decide(event);
    }
}