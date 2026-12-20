package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.util.COWArrayList;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FilterAttachableImpl_getFilterChainDecision_Test {

    private FilterAttachableImpl<String> filterAttachable;

    /**
     * Helper class to pass arguments to the parameterized test.
     */
    private static class ArgumentsHolder {

        final FilterReply reply;

        final String description;

        ArgumentsHolder(FilterReply reply, String description) {
            this.reply = reply;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        filterAttachable = new FilterAttachableImpl<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test starts with a clean instance
        filterAttachable.clearAllFilters();
    }

    private static Stream<ArgumentsHolder> immediateDecisionProvider() {
        return Stream.of(new ArgumentsHolder(FilterReply.DENY, "DENY"), new ArgumentsHolder(FilterReply.ACCEPT, "ACCEPT"));
    }

    @Test
    void returnsNeutralWhenNoFiltersPresent() {
        // given – no filters have been added
        // when
        FilterReply result = filterAttachable.getFilterChainDecision("someEvent");
        // then
        assertEquals(FilterReply.NEUTRAL, result);
    }

    @Test
    void returnsDenyWhenFirstFilterDenies(@Mock Filter<String> denyFilter, @Mock Filter<String> laterFilter) {
        // given
        when(denyFilter.decide(anyString())).thenReturn(FilterReply.DENY);
        // laterFilter should never be consulted – no stubbing needed
        filterAttachable.addFilter(denyFilter);
        filterAttachable.addFilter(laterFilter);
        // when
        FilterReply result = filterAttachable.getFilterChainDecision("event");
        // then
        assertEquals(FilterReply.DENY, result);
        // verify that iteration stopped after the deny decision
        verify(denyFilter, times(1)).decide("event");
        verifyNoMoreInteractions(laterFilter);
    }

    @Test
    void returnsAcceptWhenFirstFilterAccepts(@Mock Filter<String> acceptFilter, @Mock Filter<String> laterFilter) {
        // given
        when(acceptFilter.decide(anyString())).thenReturn(FilterReply.ACCEPT);
        // laterFilter should never be consulted – no stubbing needed
        filterAttachable.addFilter(acceptFilter);
        filterAttachable.addFilter(laterFilter);
        // when
        FilterReply result = filterAttachable.getFilterChainDecision("event");
        // then
        assertEquals(FilterReply.ACCEPT, result);
        verify(acceptFilter, times(1)).decide("event");
        verifyNoMoreInteractions(laterFilter);
    }

    @Test
    void returnsAcceptWhenSecondFilterAccepts(@Mock Filter<String> neutralFilter, @Mock Filter<String> acceptFilter) {
        // given
        when(neutralFilter.decide(anyString())).thenReturn(FilterReply.NEUTRAL);
        when(acceptFilter.decide(anyString())).thenReturn(FilterReply.ACCEPT);
        filterAttachable.addFilter(neutralFilter);
        filterAttachable.addFilter(acceptFilter);
        // when
        FilterReply result = filterAttachable.getFilterChainDecision("event");
        // then
        assertEquals(FilterReply.ACCEPT, result);
        verify(neutralFilter, times(1)).decide("event");
        verify(acceptFilter, times(1)).decide("event");
    }

    @Test
    void returnsNeutralWhenAllFiltersNeutral(@Mock Filter<String> f1, @Mock Filter<String> f2, @Mock Filter<String> f3) {
        // given
        when(f1.decide(anyString())).thenReturn(FilterReply.NEUTRAL);
        when(f2.decide(anyString())).thenReturn(FilterReply.NEUTRAL);
        when(f3.decide(anyString())).thenReturn(FilterReply.NEUTRAL);
        filterAttachable.addFilter(f1);
        filterAttachable.addFilter(f2);
        filterAttachable.addFilter(f3);
        // when
        FilterReply result = filterAttachable.getFilterChainDecision("event");
        // then
        assertEquals(FilterReply.NEUTRAL, result);
        verify(f1, times(1)).decide("event");
        verify(f2, times(1)).decide("event");
        verify(f3, times(1)).decide("event");
    }

    /**
     * Immediate decision by the first filter – DENY.
     */
    @Test
    void immediateDecisionFirstFilterDeny(@Mock Filter<String> denyFilter) {
        when(denyFilter.decide(anyString())).thenReturn(FilterReply.DENY);
        filterAttachable.addFilter(denyFilter);
        FilterReply result = filterAttachable.getFilterChainDecision("sampleEvent");
        assertEquals(FilterReply.DENY, result);
        verify(denyFilter, times(1)).decide("sampleEvent");
    }

    /**
     * Immediate decision by the first filter – ACCEPT.
     */
    @Test
    void immediateDecisionFirstFilterAccept(@Mock Filter<String> acceptFilter) {
        when(acceptFilter.decide(anyString())).thenReturn(FilterReply.ACCEPT);
        filterAttachable.addFilter(acceptFilter);
        FilterReply result = filterAttachable.getFilterChainDecision("sampleEvent");
        assertEquals(FilterReply.ACCEPT, result);
        verify(acceptFilter, times(1)).decide("sampleEvent");
    }

    /**
     * Decision after a neutral filter – second filter DENY.
     */
    @Test
    void decisionAfterNeutralSecondFilterDeny(@Mock Filter<String> neutralFilter, @Mock Filter<String> denyFilter) {
        when(neutralFilter.decide(anyString())).thenReturn(FilterReply.NEUTRAL);
        when(denyFilter.decide(anyString())).thenReturn(FilterReply.DENY);
        filterAttachable.addFilter(neutralFilter);
        filterAttachable.addFilter(denyFilter);
        FilterReply result = filterAttachable.getFilterChainDecision("sampleEvent");
        assertEquals(FilterReply.DENY, result);
        verify(neutralFilter, times(1)).decide("sampleEvent");
        verify(denyFilter, times(1)).decide("sampleEvent");
    }

    /**
     * Decision after a neutral filter – second filter ACCEPT.
     */
    @Test
    void decisionAfterNeutralSecondFilterAccept(@Mock Filter<String> neutralFilter, @Mock Filter<String> acceptFilter) {
        when(neutralFilter.decide(anyString())).thenReturn(FilterReply.NEUTRAL);
        when(acceptFilter.decide(anyString())).thenReturn(FilterReply.ACCEPT);
        filterAttachable.addFilter(neutralFilter);
        filterAttachable.addFilter(acceptFilter);
        FilterReply result = filterAttachable.getFilterChainDecision("sampleEvent");
        assertEquals(FilterReply.ACCEPT, result);
        verify(neutralFilter, times(1)).decide("sampleEvent");
        verify(acceptFilter, times(1)).decide("sampleEvent");
    }

    /**
     * All filters neutral – the chain should return NEUTRAL.
     */
    @Test
    void allFiltersNeutral(@Mock Filter<String> f1, @Mock Filter<String> f2, @Mock Filter<String> f3) {
        when(f1.decide(anyString())).thenReturn(FilterReply.NEUTRAL);
        when(f2.decide(anyString())).thenReturn(FilterReply.NEUTRAL);
        when(f3.decide(anyString())).thenReturn(FilterReply.NEUTRAL);
        filterAttachable.addFilter(f1);
        filterAttachable.addFilter(f2);
        filterAttachable.addFilter(f3);
        FilterReply result = filterAttachable.getFilterChainDecision("sampleEvent");
        assertEquals(FilterReply.NEUTRAL, result);
        verify(f1).decide("sampleEvent");
        verify(f2).decide("sampleEvent");
        verify(f3).decide("sampleEvent");
    }

    /**
     * Empty filter list – should return NEUTRAL (already covered, but kept for completeness).
     */
    @Test
    void emptyFilterListReturnsNeutral() {
        FilterReply result = filterAttachable.getFilterChainDecision("sampleEvent");
        assertEquals(FilterReply.NEUTRAL, result);
    }

    /**
     * Later decision ignored after earlier ACCEPT.
     */
    @Test
    void laterDecisionIgnoredAfterAccept(@Mock Filter<String> neutralFilter, @Mock Filter<String> acceptFilter, @Mock Filter<String> denyFilter) {
        when(neutralFilter.decide(anyString())).thenReturn(FilterReply.NEUTRAL);
        when(acceptFilter.decide(anyString())).thenReturn(FilterReply.ACCEPT);
        // denyFilter should never be invoked – no stubbing needed
        filterAttachable.addFilter(neutralFilter);
        filterAttachable.addFilter(acceptFilter);
        filterAttachable.addFilter(denyFilter);
        FilterReply result = filterAttachable.getFilterChainDecision("sampleEvent");
        assertEquals(FilterReply.ACCEPT, result);
        verify(neutralFilter).decide("sampleEvent");
        verify(acceptFilter).decide("sampleEvent");
        verifyNoInteractions(denyFilter);
    }

    /**
     * Later decision ignored after earlier DENY.
     */
    @Test
    void laterDecisionIgnoredAfterDeny(@Mock Filter<String> neutralFilter, @Mock Filter<String> denyFilter, @Mock Filter<String> acceptFilter) {
        when(neutralFilter.decide(anyString())).thenReturn(FilterReply.NEUTRAL);
        when(denyFilter.decide(anyString())).thenReturn(FilterReply.DENY);
        // acceptFilter should never be invoked – no stubbing needed
        filterAttachable.addFilter(neutralFilter);
        filterAttachable.addFilter(denyFilter);
        filterAttachable.addFilter(acceptFilter);
        FilterReply result = filterAttachable.getFilterChainDecision("sampleEvent");
        assertEquals(FilterReply.DENY, result);
        verify(neutralFilter).decide("sampleEvent");
        verify(denyFilter).decide("sampleEvent");
        verifyNoInteractions(acceptFilter);
    }

    /**
     * Filters cleared before decision – the chain must behave as empty.
     */
    @Test
    void filtersClearedBeforeDecision(@Mock Filter<String> anyFilter) {
        // No stubbing – the filter will never be called after being cleared
        filterAttachable.addFilter(anyFilter);
        // remove the previously added filter
        filterAttachable.clearAllFilters();
        FilterReply result = filterAttachable.getFilterChainDecision("sampleEvent");
        assertEquals(FilterReply.NEUTRAL, result);
        // The filter should not have been called because it was removed
        verifyNoInteractions(anyFilter);
    }

    /**
     * Null filter in the chain – expect NullPointerException when iterated.
     */
    @Test
    void nullFilterInChainThrowsNPE() throws Exception {
        // Use reflection to inject a null entry into the internal COWArrayList
        Field listField = FilterAttachableImpl.class.getDeclaredField("filterList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        COWArrayList<Filter<String>> list = (COWArrayList<Filter<String>>) listField.get(filterAttachable);
        // Replace the internal array with one containing a null element
        list = new COWArrayList<>(new Filter[] { null });
        listField.set(filterAttachable, list);
        // The call should throw NPE because the method will try to invoke decide on null
        assertThrows(NullPointerException.class, () -> filterAttachable.getFilterChainDecision("sampleEvent"));
    }

    /**
     * Null event handling – a filter that validates its argument throws IllegalArgumentException.
     */
    @Test
    void nullEventPropagatesIllegalArgumentException(@Mock Filter<String> validatingFilter) {
        when(validatingFilter.decide(isNull())).thenThrow(new IllegalArgumentException("event must not be null"));
        filterAttachable.addFilter(validatingFilter);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> filterAttachable.getFilterChainDecision(null));
        assertEquals("event must not be null", ex.getMessage());
        verify(validatingFilter, times(1)).decide(isNull());
    }

    /**
     * Filter throws unchecked RuntimeException – it should bubble up unchanged.
     */
    @Test
    void filterThrowsRuntimeException(@Mock Filter<String> explodingFilter) {
        when(explodingFilter.decide(anyString())).thenThrow(new RuntimeException("boom"));
        filterAttachable.addFilter(explodingFilter);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> filterAttachable.getFilterChainDecision("sampleEvent"));
        assertEquals("boom", ex.getMessage());
        verify(explodingFilter, times(1)).decide("sampleEvent");
    }

    @ParameterizedTest(name = "first filter returns {1}")
    @MethodSource("immediateDecisionProvider")
    void immediateDecisionFirstFilterParameterized(ArgumentsHolder holder, @Mock Filter<String> firstFilter) {
        when(firstFilter.decide(anyString())).thenReturn(holder.reply);
        filterAttachable.addFilter(firstFilter);
        FilterReply result = filterAttachable.getFilterChainDecision("sampleEvent");
        assertEquals(holder.reply, result);
        verify(firstFilter, times(1)).decide("sampleEvent");
    }
}
