package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UnsynchronizedAppenderBase_getFilterChainDecision_Test {

    private TestAppender appender;

    @Mock
    private Filter<Object> // will return FilterReply.DENY
    mockFilterDeny;

    @Mock
    private Filter<Object> // will return FilterReply.ACCEPT
    mockFilterAccept;

    @Mock
    private Filter<Object> // will return FilterReply.NEUTRAL
    mockFilterNeutral;

    private final Object dummyEvent = new Object();

    @Mock
    private Filter<Object> // throws RuntimeException
    mockFilterException;

    private final Object sampleEvent = new Object();

    /**
     * Minimal concrete implementation of the abstract class – only {@code append} is required.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – the tests focus exclusively on filter‑chain behaviour.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
        // The appender does not need to be started for filter‑chain decisions.
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure a clean state for the next test.
        appender.clearAllFilters();
    }

    @Test
    void whenNoFilters_thenDecisionIsNeutral() {
        // No filter added to the appender.
        FilterReply decision = appender.getFilterChainDecision(dummyEvent);
        assertEquals(FilterReply.NEUTRAL, decision, "Without any attached filters the decision should be NEUTRAL");
    }

    @Test
    void whenSingleDenyFilter_thenDecisionIsDeny() {
        when(mockFilterDeny.decide(dummyEvent)).thenReturn(FilterReply.DENY);
        appender.addFilter(mockFilterDeny);
        FilterReply decision = appender.getFilterChainDecision(dummyEvent);
        assertEquals(FilterReply.DENY, decision, "A single DENY filter should cause the chain decision to be DENY");
    }

    @Test
    void whenFirstFilterNeutralSecondAccept_thenDecisionIsAccept() {
        when(mockFilterNeutral.decide(dummyEvent)).thenReturn(FilterReply.NEUTRAL);
        when(mockFilterAccept.decide(dummyEvent)).thenReturn(FilterReply.ACCEPT);
        // Order matters – filters are evaluated in the order they are added.
        appender.addFilter(mockFilterNeutral);
        appender.addFilter(mockFilterAccept);
        FilterReply decision = appender.getFilterChainDecision(dummyEvent);
        assertEquals(FilterReply.ACCEPT, decision, "The chain should return ACCEPT when a preceding NEUTRAL filter is followed by an ACCEPT filter");
    }

    @Test
    void whenFirstFilterDenyThenAccept_thenDecisionIsDeny() {
        when(mockFilterDeny.decide(dummyEvent)).thenReturn(FilterReply.DENY);
        // The ACCEPT filter will never be consulted because the chain stops at DENY.
        appender.addFilter(mockFilterDeny);
        appender.addFilter(mockFilterAccept);
        FilterReply decision = appender.getFilterChainDecision(dummyEvent);
        assertEquals(FilterReply.DENY, decision, "The chain should stop at the first DENY filter, ignoring subsequent filters");
    }

    @Test
    void testGetFilterChainDecision_NoFilters() {
        // No filter attached.
        FilterReply decision = appender.getFilterChainDecision(sampleEvent);
        assertEquals(FilterReply.NEUTRAL, decision, "Without any attached filters the decision should be NEUTRAL");
    }

    @Test
    void testGetFilterChainDecision_SingleFilterAccept() {
        when(mockFilterAccept.decide(sampleEvent)).thenReturn(FilterReply.ACCEPT);
        appender.addFilter(mockFilterAccept);
        FilterReply decision = appender.getFilterChainDecision(sampleEvent);
        assertEquals(FilterReply.ACCEPT, decision, "A single ACCEPT filter should cause the chain decision to be ACCEPT");
    }

    @Test
    void testGetFilterChainDecision_SingleFilterDeny() {
        when(mockFilterDeny.decide(sampleEvent)).thenReturn(FilterReply.DENY);
        appender.addFilter(mockFilterDeny);
        FilterReply decision = appender.getFilterChainDecision(sampleEvent);
        assertEquals(FilterReply.DENY, decision, "A single DENY filter should cause the chain decision to be DENY");
    }

    @Test
    void testGetFilterChainDecision_SingleFilterNeutral() {
        when(mockFilterNeutral.decide(sampleEvent)).thenReturn(FilterReply.NEUTRAL);
        appender.addFilter(mockFilterNeutral);
        FilterReply decision = appender.getFilterChainDecision(sampleEvent);
        assertEquals(FilterReply.NEUTRAL, decision, "A single NEUTRAL filter should leave the chain decision as NEUTRAL");
    }

    @Test
    void testGetFilterChainDecision_MultipleFilters_FirstAccept() {
        // First filter returns ACCEPT, second returns DENY – second must be ignored.
        when(mockFilterAccept.decide(sampleEvent)).thenReturn(FilterReply.ACCEPT);
        // The DENY filter is never invoked because the chain stops at ACCEPT.
        appender.addFilter(mockFilterAccept);
        appender.addFilter(mockFilterDeny);
        FilterReply decision = appender.getFilterChainDecision(sampleEvent);
        assertEquals(FilterReply.ACCEPT, decision, "When the first filter returns ACCEPT, later filters must be ignored");
    }

    @Test
    void testGetFilterChainDecision_MultipleFilters_FirstDenyAfterNeutral() {
        // First filter NEUTRAL, second DENY → final decision DENY.
        when(mockFilterNeutral.decide(sampleEvent)).thenReturn(FilterReply.NEUTRAL);
        when(mockFilterDeny.decide(sampleEvent)).thenReturn(FilterReply.DENY);
        appender.addFilter(mockFilterNeutral);
        appender.addFilter(mockFilterDeny);
        FilterReply decision = appender.getFilterChainDecision(sampleEvent);
        assertEquals(FilterReply.DENY, decision, "Chain should return DENY when a NEUTRAL filter is followed by a DENY filter");
    }

    @Test
    void testGetFilterChainDecision_MultipleFilters_AllNeutral() {
        // All filters return NEUTRAL → final decision NEUTRAL.
        when(mockFilterNeutral.decide(sampleEvent)).thenReturn(FilterReply.NEUTRAL);
        Filter<Object> anotherNeutral = mock(Filter.class);
        when(anotherNeutral.decide(sampleEvent)).thenReturn(FilterReply.NEUTRAL);
        appender.addFilter(mockFilterNeutral);
        appender.addFilter(anotherNeutral);
        FilterReply decision = appender.getFilterChainDecision(sampleEvent);
        assertEquals(FilterReply.NEUTRAL, decision, "If every filter returns NEUTRAL the chain decision must be NEUTRAL");
    }

    @Test
    void testGetFilterChainDecision_ClearFilters() {
        // Add a filter, clear it, then verify the chain behaves as if no filters exist.
        appender.addFilter(mockFilterDeny);
        appender.clearAllFilters();
        FilterReply decision = appender.getFilterChainDecision(sampleEvent);
        assertEquals(FilterReply.NEUTRAL, decision, "After clearAllFilters() the decision should revert to NEUTRAL");
    }

    @Test
    void testGetFilterChainDecision_NullEvent() {
        // Passing null should not throw and should yield the default NEUTRAL decision.
        FilterReply decision = appender.getFilterChainDecision(null);
        assertEquals(FilterReply.NEUTRAL, decision, "A null event must result in the default NEUTRAL decision");
    }

    @Test
    void testGetFilterChainDecision_NullFilterAdded() {
        // Adding a null filter leads to a NullPointerException when the chain is evaluated.
        appender.addFilter(null);
        assertThrows(NullPointerException.class, () -> appender.getFilterChainDecision(sampleEvent), "Adding a null filter should cause NPE during decision evaluation");
    }

    @Test
    void testGetFilterChainDecision_FilterThrowsRuntimeException() {
        // The filter's decide method throws; the exception must propagate unchanged.
        when(mockFilterException.decide(sampleEvent)).thenThrow(new RuntimeException("boom"));
        appender.addFilter(mockFilterException);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> appender.getFilterChainDecision(sampleEvent), "A RuntimeException thrown by a filter must propagate to the caller");
        assertEquals("boom", thrown.getMessage());
    }
}
