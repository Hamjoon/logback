package ch.qos.logback.core.spi;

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
import java.lang.reflect.Field;
import java.util.stream.Stream;
import ch.qos.logback.core.util.COWArrayList;

@ExtendWith(MockitoExtension.class)
class FilterAttachableImpl_getFilterChainDecision_Test {

    private FilterAttachableImpl<String> filterAttachable;

    @BeforeEach
    void setupBeforeEach() {
        filterAttachable = new FilterAttachableImpl<>();
    }

    @Test
    void returnsDenyWhenFirstFilterDenies(@Mock Filter<String> denyFilter) {
        // given
        when(denyFilter.decide(anyString())).thenReturn(FilterReply.DENY);
        filterAttachable.addFilter(denyFilter);
        // when
        FilterReply result = filterAttachable.getFilterChainDecision("any event");
        // then
        assertEquals(FilterReply.DENY, result);
        verify(denyFilter, times(1)).decide(anyString());
    }

    @Test
    void returnsAcceptWhenFirstFilterAccepts(@Mock Filter<String> acceptFilter) {
        // given
        when(acceptFilter.decide(anyString())).thenReturn(FilterReply.ACCEPT);
        filterAttachable.addFilter(acceptFilter);
        // when
        FilterReply result = filterAttachable.getFilterChainDecision("any event");
        // then
        assertEquals(FilterReply.ACCEPT, result);
        verify(acceptFilter, times(1)).decide(anyString());
    }

    @Test
    void continuesToNextFilterWhenFirstIsNeutral(@Mock Filter<String> neutralFilter, @Mock Filter<String> denyFilter) {
        // given
        when(neutralFilter.decide(anyString())).thenReturn(FilterReply.NEUTRAL);
        when(denyFilter.decide(anyString())).thenReturn(FilterReply.DENY);
        filterAttachable.addFilter(neutralFilter);
        filterAttachable.addFilter(denyFilter);
        // when
        FilterReply result = filterAttachable.getFilterChainDecision("any event");
        // then
        assertEquals(FilterReply.DENY, result);
        verify(neutralFilter, times(1)).decide(anyString());
        verify(denyFilter, times(1)).decide(anyString());
    }

    @Test
    void returnsNeutralWhenAllFiltersNeutralOrNoFilters(@Mock Filter<String> neutralFilter) {
        // given – case with a single neutral filter
        when(neutralFilter.decide(anyString())).thenReturn(FilterReply.NEUTRAL);
        filterAttachable.addFilter(neutralFilter);
        // when
        FilterReply resultWithOneNeutral = filterAttachable.getFilterChainDecision("event");
        // then
        assertEquals(FilterReply.NEUTRAL, resultWithOneNeutral);
        verify(neutralFilter, times(1)).decide(anyString());
        // given – case with no filters at all
        filterAttachable.clearAllFilters();
        // when
        FilterReply resultWithNoFilters = filterAttachable.getFilterChainDecision("event");
        // then
        assertEquals(FilterReply.NEUTRAL, resultWithNoFilters);
    }

    /**
     * No filters attached – should return NEUTRAL.
     */
    @Test
    void noFiltersAttached_returnsNeutral() {
        // when
        FilterReply result = filterAttachable.getFilterChainDecision("sampleEvent");
        // then
        assertEquals(FilterReply.NEUTRAL, result);
    }

    /**
     * Single filter returns ACCEPT – should short‑circuit and return ACCEPT.
     */
    @Test
    void singleFilterReturnsAccept_returnsAccept(@Mock Filter<String> acceptFilter) {
        when(acceptFilter.decide(anyString())).thenReturn(FilterReply.ACCEPT);
        filterAttachable.addFilter(acceptFilter);
        FilterReply result = filterAttachable.getFilterChainDecision("sampleEvent");
        assertEquals(FilterReply.ACCEPT, result);
        verify(acceptFilter, times(1)).decide(anyString());
    }

    /**
     * Single filter returns DENY – should short‑circuit and return DENY.
     */
    @Test
    void singleFilterReturnsDeny_returnsDeny(@Mock Filter<String> denyFilter) {
        when(denyFilter.decide(anyString())).thenReturn(FilterReply.DENY);
        filterAttachable.addFilter(denyFilter);
        FilterReply result = filterAttachable.getFilterChainDecision("sampleEvent");
        assertEquals(FilterReply.DENY, result);
        verify(denyFilter, times(1)).decide(anyString());
    }

    /**
     * Multiple filters – first NEUTRAL, second ACCEPT – third filter must not be invoked.
     */
    @Test
    void multipleFilters_firstNeutralSecondAccept_thirdIgnored(@Mock Filter<String> first, @Mock Filter<String> second, @Mock Filter<String> third) {
        when(first.decide(anyString())).thenReturn(FilterReply.NEUTRAL);
        when(second.decide(anyString())).thenReturn(FilterReply.ACCEPT);
        // No stubbing for the third filter – it must remain untouched
        filterAttachable.addFilter(first);
        filterAttachable.addFilter(second);
        filterAttachable.addFilter(third);
        FilterReply result = filterAttachable.getFilterChainDecision("sampleEvent");
        assertEquals(FilterReply.ACCEPT, result);
        verify(first, times(1)).decide(anyString());
        verify(second, times(1)).decide(anyString());
        verifyNoInteractions(third);
    }

    /**
     * Multiple filters – first DENY, later filters ignored.
     */
    @Test
    void multipleFilters_firstDeny_othersIgnored(@Mock Filter<String> first, @Mock Filter<String> second, @Mock Filter<String> third) {
        when(first.decide(anyString())).thenReturn(FilterReply.DENY);
        // No stubbing for second and third filters – they must stay untouched
        filterAttachable.addFilter(first);
        filterAttachable.addFilter(second);
        filterAttachable.addFilter(third);
        FilterReply result = filterAttachable.getFilterChainDecision("sampleEvent");
        assertEquals(FilterReply.DENY, result);
        verify(first, times(1)).decide(anyString());
        verifyNoInteractions(second, third);
    }

    /**
     * All filters return NEUTRAL – final result should be NEUTRAL.
     */
    @Test
    void allFiltersNeutral_returnsNeutral(@Mock Filter<String> f1, @Mock Filter<String> f2, @Mock Filter<String> f3) {
        when(f1.decide(anyString())).thenReturn(FilterReply.NEUTRAL);
        when(f2.decide(anyString())).thenReturn(FilterReply.NEUTRAL);
        when(f3.decide(anyString())).thenReturn(FilterReply.NEUTRAL);
        filterAttachable.addFilter(f1);
        filterAttachable.addFilter(f2);
        filterAttachable.addFilter(f3);
        FilterReply result = filterAttachable.getFilterChainDecision("sampleEvent");
        assertEquals(FilterReply.NEUTRAL, result);
        verify(f1, times(1)).decide(anyString());
        verify(f2, times(1)).decide(anyString());
        verify(f3, times(1)).decide(anyString());
    }

    /**
     * Clear filters after adding – should behave as if no filters are attached.
     */
    @Test
    void clearFiltersAfterAdding_returnsNeutral(@Mock Filter<String> acceptFilter) {
        // No stubbing needed – after clear the filter is never consulted
        filterAttachable.addFilter(acceptFilter);
        filterAttachable.clearAllFilters();
        FilterReply result = filterAttachable.getFilterChainDecision("sampleEvent");
        assertEquals(FilterReply.NEUTRAL, result);
        // The filter was never consulted because the list was cleared
        verifyNoInteractions(acceptFilter);
    }

    /**
     * Filter returns null – treated as no decision, chain continues (single filter).
     */
    @Test
    void filterReturnsNullDecision_returnsNeutral(@Mock Filter<String> nullFilter) {
        when(nullFilter.decide(anyString())).thenReturn(null);
        filterAttachable.addFilter(nullFilter);
        FilterReply result = filterAttachable.getFilterChainDecision("sampleEvent");
        assertEquals(FilterReply.NEUTRAL, result);
        verify(nullFilter, times(1)).decide(anyString());
    }

    /**
     * Null decision followed by ACCEPT – should return ACCEPT.
     */
    @Test
    void nullDecisionFollowedByAccept_returnsAccept(@Mock Filter<String> nullFilter, @Mock Filter<String> acceptFilter) {
        when(nullFilter.decide(anyString())).thenReturn(null);
        when(acceptFilter.decide(anyString())).thenReturn(FilterReply.ACCEPT);
        filterAttachable.addFilter(nullFilter);
        filterAttachable.addFilter(acceptFilter);
        FilterReply result = filterAttachable.getFilterChainDecision("sampleEvent");
        assertEquals(FilterReply.ACCEPT, result);
        verify(nullFilter, times(1)).decide(anyString());
        verify(acceptFilter, times(1)).decide(anyString());
    }

    /**
     * Null decision followed by DENY – should return DENY.
     */
    @Test
    void nullDecisionFollowedByDeny_returnsDeny(@Mock Filter<String> nullFilter, @Mock Filter<String> denyFilter) {
        when(nullFilter.decide(anyString())).thenReturn(null);
        when(denyFilter.decide(anyString())).thenReturn(FilterReply.DENY);
        filterAttachable.addFilter(nullFilter);
        filterAttachable.addFilter(denyFilter);
        FilterReply result = filterAttachable.getFilterChainDecision("sampleEvent");
        assertEquals(FilterReply.DENY, result);
        verify(nullFilter, times(1)).decide(anyString());
        verify(denyFilter, times(1)).decide(anyString());
    }

    /**
     * Filter throws RuntimeException – exception must propagate.
     */
    @Test
    void filterThrowsRuntimeException_propagates(@Mock Filter<String> badFilter) {
        when(badFilter.decide(anyString())).thenThrow(new RuntimeException("boom"));
        filterAttachable.addFilter(badFilter);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> filterAttachable.getFilterChainDecision("sampleEvent"));
        assertEquals("boom", ex.getMessage());
        verify(badFilter, times(1)).decide(anyString());
    }

    /**
     * Event is null – filter returns ACCEPT.
     */
    @Test
    void nullEvent_filterAccepts_returnsAccept(@Mock Filter<String> acceptFilter) {
        when(acceptFilter.decide(isNull())).thenReturn(FilterReply.ACCEPT);
        filterAttachable.addFilter(acceptFilter);
        FilterReply result = filterAttachable.getFilterChainDecision(null);
        assertEquals(FilterReply.ACCEPT, result);
        verify(acceptFilter, times(1)).decide(isNull());
    }

    /**
     * Event is null – filter returns DENY.
     */
    @Test
    void nullEvent_filterDenies_returnsDeny(@Mock Filter<String> denyFilter) {
        when(denyFilter.decide(isNull())).thenReturn(FilterReply.DENY);
        filterAttachable.addFilter(denyFilter);
        FilterReply result = filterAttachable.getFilterChainDecision(null);
        assertEquals(FilterReply.DENY, result);
        verify(denyFilter, times(1)).decide(isNull());
    }

    /**
     * Event is null – filter returns NEUTRAL, no other filters.
     */
    @Test
    void nullEvent_filterNeutral_returnsNeutral(@Mock Filter<String> neutralFilter) {
        when(neutralFilter.decide(isNull())).thenReturn(FilterReply.NEUTRAL);
        filterAttachable.addFilter(neutralFilter);
        FilterReply result = filterAttachable.getFilterChainDecision(null);
        assertEquals(FilterReply.NEUTRAL, result);
        verify(neutralFilter, times(1)).decide(isNull());
    }

    /**
     * Multiple filters – first NEUTRAL, second null, third ACCEPT.
     */
    @Test
    void multipleFilters_neutralNullAccept_returnsAccept(@Mock Filter<String> f1, @Mock Filter<String> f2, @Mock Filter<String> f3) {
        when(f1.decide(anyString())).thenReturn(FilterReply.NEUTRAL);
        when(f2.decide(anyString())).thenReturn(null);
        when(f3.decide(anyString())).thenReturn(FilterReply.ACCEPT);
        filterAttachable.addFilter(f1);
        filterAttachable.addFilter(f2);
        filterAttachable.addFilter(f3);
        FilterReply result = filterAttachable.getFilterChainDecision("sampleEvent");
        assertEquals(FilterReply.ACCEPT, result);
        verify(f1, times(1)).decide(anyString());
        verify(f2, times(1)).decide(anyString());
        verify(f3, times(1)).decide(anyString());
    }

    /**
     * Multiple filters – first null, second DENY, third ACCEPT (ignored).
     */
    @Test
    void multipleFilters_nullThenDeny_thenAcceptIgnored(@Mock Filter<String> f1, @Mock Filter<String> f2, @Mock Filter<String> f3) {
        when(f1.decide(anyString())).thenReturn(null);
        when(f2.decide(anyString())).thenReturn(FilterReply.DENY);
        // No stubbing for the third filter – it must stay untouched
        filterAttachable.addFilter(f1);
        filterAttachable.addFilter(f2);
        filterAttachable.addFilter(f3);
        FilterReply result = filterAttachable.getFilterChainDecision("sampleEvent");
        assertEquals(FilterReply.DENY, result);
        verify(f1, times(1)).decide(anyString());
        verify(f2, times(1)).decide(anyString());
        verifyNoInteractions(f3);
    }

    /**
     * Null filter element in the internal list – should cause NullPointerException.
     */
    @Test
    void nullFilterElementInList_throwsNullPointerException() throws Exception {
        // Insert a null entry directly into the internal COWArrayList via reflection
        Field listField = FilterAttachableImpl.class.getDeclaredField("filterList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        COWArrayList<Filter<String>> internalList = (COWArrayList<Filter<String>>) listField.get(filterAttachable);
        // add a null filter
        internalList.add(null);
        // The method will try to invoke decide on the null entry and throw NPE
        assertThrows(NullPointerException.class, () -> filterAttachable.getFilterChainDecision("sampleEvent"));
    }

    /**
     * Filter throws IllegalArgumentException – exception must propagate.
     */
    @Test
    void filterThrowsIllegalArgumentException_propagates(@Mock Filter<String> badFilter) {
        when(badFilter.decide(anyString())).thenThrow(new IllegalArgumentException("bad arg"));
        filterAttachable.addFilter(badFilter);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> filterAttachable.getFilterChainDecision("sampleEvent"));
        assertEquals("bad arg", ex.getMessage());
        verify(badFilter, times(1)).decide(anyString());
    }

    /**
     * Filter throws AssertionError (an Error subclass) – should propagate unchanged.
     */
    @Test
    void filterThrowsAssertionError_propagates(@Mock Filter<String> badFilter) {
        when(badFilter.decide(anyString())).thenThrow(new AssertionError("assert fail"));
        filterAttachable.addFilter(badFilter);
        AssertionError err = assertThrows(AssertionError.class, () -> filterAttachable.getFilterChainDecision("sampleEvent"));
        assertEquals("assert fail", err.getMessage());
        verify(badFilter, times(1)).decide(anyString());
    }

    /**
     * Event type mismatch causing ClassCastException inside filter.
     */
    @Test
    void eventTypeMismatch_causesClassCastException() {
        // Create a real Filter that casts the event to String and thus fails for Integer
        Filter<Object> castingFilter = new Filter<>() {

            @Override
            public FilterReply decide(Object event) {
                // This cast will throw ClassCastException when event is Integer
                String s = (String) event;
                // never reached
                return FilterReply.NEUTRAL;
            }
        };
        // The FilterAttachableImpl is generic on String, but we can bypass via raw type
        @SuppressWarnings("unchecked")
        FilterAttachableImpl rawInstance = new FilterAttachableImpl();
        rawInstance.addFilter(castingFilter);
        assertThrows(ClassCastException.class, () -> rawInstance.getFilterChainDecision(123));
    }
}
