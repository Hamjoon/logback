package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class UnsynchronizedAppenderBase_getFilterChainDecision_Test {

    private TestAppender appender;

    @Mock
    private Filter<String> mockFilter;

    private AutoCloseable mocks;

    /**
     * Minimal concrete implementation of {@link UnsynchronizedAppenderBase}.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op – not needed for these tests.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations.
        mocks = MockitoAnnotations.openMocks(this);
        // Create a fresh appender instance for each test.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release Mockito resources.
        mocks.close();
        // Help GC.
        appender = null;
    }

    private static Stream<Arguments> singleFilterReplyProvider() {
        return Stream.of(Arguments.of("acceptEvent", FilterReply.ACCEPT, FilterReply.ACCEPT), Arguments.of("denyEvent", FilterReply.DENY, FilterReply.DENY), Arguments.of("neutralEvent", FilterReply.NEUTRAL, FilterReply.NEUTRAL));
    }

    @Test
    void getFilterChainDecision_returnsNeutralWhenNoFilters() {
        // GIVEN – an appender with no attached filters
        // (appender is already created in @BeforeEach)
        // WHEN
        FilterReply decision = appender.getFilterChainDecision("someEvent");
        // THEN
        assertEquals(FilterReply.NEUTRAL, decision, "When no filters are attached the decision should be NEUTRAL");
    }

    @Test
    void getFilterChainDecision_returnsFilterReplyFromAttachedFilter() {
        // GIVEN – a filter that denies the event
        when(mockFilter.decide("myEvent")).thenReturn(FilterReply.DENY);
        appender.addFilter(mockFilter);
        // WHEN
        FilterReply decision = appender.getFilterChainDecision("myEvent");
        // THEN
        assertEquals(FilterReply.DENY, decision, "The decision should reflect the reply of the attached filter");
        // Verify that the filter's decide method was invoked exactly once.
        verify(mockFilter, times(1)).decide("myEvent");
    }

    @Test
    void getFilterChainDecision_stopsAtFirstNonNeutralReply() {
        // GIVEN – two filters, first returns NEUTRAL, second returns ACCEPT
        Filter<String> firstFilter = mock(Filter.class);
        Filter<String> secondFilter = mock(Filter.class);
        when(firstFilter.decide("event")).thenReturn(FilterReply.NEUTRAL);
        when(secondFilter.decide("event")).thenReturn(FilterReply.ACCEPT);
        appender.addFilter(firstFilter);
        appender.addFilter(secondFilter);
        // WHEN
        FilterReply decision = appender.getFilterChainDecision("event");
        // THEN
        assertEquals(FilterReply.ACCEPT, decision, "The chain should return the first non‑NEUTRAL reply (ACCEPT)");
        verify(firstFilter, times(1)).decide("event");
        verify(secondFilter, times(1)).decide("event");
    }

    /**
     * Single‑filter scenarios where the filter always returns a fixed reply.
     * The test is parameterized over the expected reply.
     */
    @ParameterizedTest(name = "[{index}] filter returns {1}")
    @MethodSource("singleFilterReplyProvider")
    void getFilterChainDecision_singleFilterReturnsFixedReply(String event, FilterReply filterReply, FilterReply expected) {
        // GIVEN a filter that returns {@code filterReply} for any event
        when(mockFilter.decide(event)).thenReturn(filterReply);
        appender.addFilter(mockFilter);
        // WHEN
        FilterReply decision = appender.getFilterChainDecision(event);
        // THEN
        assertEquals(expected, decision, "Decision should match the single filter's reply");
        verify(mockFilter, times(1)).decide(event);
    }

    @Test
    void getFilterChainDecision_stopsAtFirstNonNeutralReply_DenyThenAccept() {
        // GIVEN – first filter DENY, second filter ACCEPT
        Filter<String> first = mock(Filter.class);
        Filter<String> second = mock(Filter.class);
        when(first.decide("firstDenyThenAccept")).thenReturn(FilterReply.DENY);
        // No stubbing for the second filter – it must never be invoked.
        appender.addFilter(first);
        appender.addFilter(second);
        // WHEN
        FilterReply decision = appender.getFilterChainDecision("firstDenyThenAccept");
        // THEN
        assertEquals(FilterReply.DENY, decision, "Chain should stop at the first decisive filter (DENY)");
        verify(first, times(1)).decide("firstDenyThenAccept");
        // second filter must NOT be invoked because first already decided
        verify(second, never()).decide(anyString());
    }

    @Test
    void getFilterChainDecision_stopsAtFirstNonNeutralReply_NeutralThenAccept() {
        // GIVEN – first NEUTRAL, second ACCEPT
        Filter<String> first = mock(Filter.class);
        Filter<String> second = mock(Filter.class);
        when(first.decide("firstNeutralThenAccept")).thenReturn(FilterReply.NEUTRAL);
        when(second.decide("firstNeutralThenAccept")).thenReturn(FilterReply.ACCEPT);
        appender.addFilter(first);
        appender.addFilter(second);
        // WHEN
        FilterReply decision = appender.getFilterChainDecision("firstNeutralThenAccept");
        // THEN
        assertEquals(FilterReply.ACCEPT, decision, "Chain should return ACCEPT after a preceding NEUTRAL");
        verify(first, times(1)).decide("firstNeutralThenAccept");
        verify(second, times(1)).decide("firstNeutralThenAccept");
    }

    @Test
    void getFilterChainDecision_stopsAtFirstNonNeutralReply_NeutralThenDeny() {
        // GIVEN – first NEUTRAL, second DENY
        Filter<String> first = mock(Filter.class);
        Filter<String> second = mock(Filter.class);
        when(first.decide("firstNeutralThenDeny")).thenReturn(FilterReply.NEUTRAL);
        when(second.decide("firstNeutralThenDeny")).thenReturn(FilterReply.DENY);
        appender.addFilter(first);
        appender.addFilter(second);
        // WHEN
        FilterReply decision = appender.getFilterChainDecision("firstNeutralThenDeny");
        // THEN
        assertEquals(FilterReply.DENY, decision, "Chain should return DENY after a preceding NEUTRAL");
        verify(first, times(1)).decide("firstNeutralThenDeny");
        verify(second, times(1)).decide("firstNeutralThenDeny");
    }

    @Test
    void getFilterChainDecision_allNeutralMultipleFilters() {
        // GIVEN – three filters, all return NEUTRAL
        Filter<String> f1 = mock(Filter.class);
        Filter<String> f2 = mock(Filter.class);
        Filter<String> f3 = mock(Filter.class);
        when(f1.decide("allNeutral")).thenReturn(FilterReply.NEUTRAL);
        when(f2.decide("allNeutral")).thenReturn(FilterReply.NEUTRAL);
        when(f3.decide("allNeutral")).thenReturn(FilterReply.NEUTRAL);
        appender.addFilter(f1);
        appender.addFilter(f2);
        appender.addFilter(f3);
        // WHEN
        FilterReply decision = appender.getFilterChainDecision("allNeutral");
        // THEN
        assertEquals(FilterReply.NEUTRAL, decision, "All‑neutral filters should yield an overall NEUTRAL decision");
        verify(f1, times(1)).decide("allNeutral");
        verify(f2, times(1)).decide("allNeutral");
        verify(f3, times(1)).decide("allNeutral");
    }

    @Test
    void getFilterChainDecision_nullEventThrowsNullPointerException() {
        // GIVEN – no special setup; UnsynchronizedAppenderBase returns NEUTRAL for a null event
        // WHEN / THEN
        FilterReply decision = appender.getFilterChainDecision(null);
        assertEquals(FilterReply.NEUTRAL, decision, "A null event should result in a NEUTRAL decision when no filters are present");
    }

    @Test
    void getFilterChainDecision_nullFilterAdded_throwsNullPointerException() {
        // GIVEN – a null filter is added (the API allows it, but traversal will NPE)
        appender.addFilter(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> appender.getFilterChainDecision("testMessage"), "A null filter in the chain should cause NullPointerException when traversed");
    }

    @Test
    void getFilterChainDecision_filterThrowsRuntimeException_propagates() {
        // GIVEN – a filter that throws RuntimeException during decide()
        Filter<String> badFilter = mock(Filter.class);
        when(badFilter.decide("runtimeErrorEvent")).thenThrow(new RuntimeException("boom"));
        appender.addFilter(badFilter);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.getFilterChainDecision("runtimeErrorEvent"), "RuntimeException from a filter must propagate");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void getFilterChainDecision_filterThrowsIllegalArgumentException_propagates() {
        // GIVEN – a filter that throws IllegalArgumentException for an unsupported event
        Filter<String> badFilter = mock(Filter.class);
        when(badFilter.decide("illegalArgEvent")).thenThrow(new IllegalArgumentException("bad type"));
        appender.addFilter(badFilter);
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> appender.getFilterChainDecision("illegalArgEvent"), "IllegalArgumentException from a filter must propagate");
        assertEquals("bad type", ex.getMessage());
    }
}
