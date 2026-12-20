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
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FilterAttachableImpl_getFilterChainDecision_Test {

    /**
     * Instance under test.
     */
    private FilterAttachableImpl<String> filterAttachable;

    /**
     * A mock filter that will be added to the attachable.
     */
    @Mock
    private Filter<String> mockFilter1;

    @Mock
    private Filter<String> mockFilter2;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test contamination.
        filterAttachable = new FilterAttachableImpl<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the filters to guarantee a clean state for the next test.
        filterAttachable.clearAllFilters();
    }

    /**
     * Provides the different exception scenarios described in the JSON test case.
     *
     * @return a stream of arguments: description, event argument, expected exception class,
     *         and a consumer that configures the mock filter to throw the exception.
     */
    private static Stream<Arguments> exceptionScenariosProvider() {
        return Stream.of(// Scenario 1 – null event causes a NullPointerException inside the filter.
        Arguments.of("null event – filter dereferences argument", null, NullPointerException.class, (Consumer<Filter<String>>) f -> doThrow(new NullPointerException()).when(f).decide(null)), // Scenario 2 – non‑null event causes an IllegalArgumentException inside the filter.
        Arguments.of("non‑null event – filter throws IllegalArgumentException", "someEvent", IllegalArgumentException.class, (Consumer<Filter<String>>) f -> doThrow(new IllegalArgumentException()).when(f).decide("someEvent")));
    }

    @Test
    void whenNoFilters_thenDecisionIsNeutral() {
        // GIVEN – an empty FilterAttachableImpl (setup already provides this)
        // WHEN
        FilterReply result = filterAttachable.getFilterChainDecision("event");
        // THEN
        assertEquals(FilterReply.NEUTRAL, result, "With no attached filters the decision should be NEUTRAL");
    }

    @Test
    void whenFirstFilterDenies_thenDecisionIsDeny() {
        // GIVEN
        when(mockFilter1.decide("event")).thenReturn(FilterReply.DENY);
        filterAttachable.addFilter(mockFilter1);
        // Adding a second filter to ensure the chain stops after the first decision.
        filterAttachable.addFilter(mockFilter2);
        // No stubbing for mockFilter2 – we only want to verify that it is never called.
        // WHEN
        FilterReply result = filterAttachable.getFilterChainDecision("event");
        // THEN
        assertEquals(FilterReply.DENY, result);
        verify(mockFilter1, times(1)).decide("event");
        // second filter must not be consulted
        verifyNoInteractions(mockFilter2);
    }

    @Test
    void whenFirstFilterAccepts_thenDecisionIsAccept() {
        // GIVEN
        when(mockFilter1.decide("event")).thenReturn(FilterReply.ACCEPT);
        filterAttachable.addFilter(mockFilter1);
        filterAttachable.addFilter(mockFilter2);
        // No stubbing for mockFilter2 – we only want to verify that it is never called.
        // WHEN
        FilterReply result = filterAttachable.getFilterChainDecision("event");
        // THEN
        assertEquals(FilterReply.ACCEPT, result);
        verify(mockFilter1, times(1)).decide("event");
        verifyNoInteractions(mockFilter2);
    }

    @Test
    void whenFirstFilterNeutralAndSecondDenies_thenDecisionIsDeny() {
        // GIVEN
        when(mockFilter1.decide("event")).thenReturn(FilterReply.NEUTRAL);
        when(mockFilter2.decide("event")).thenReturn(FilterReply.DENY);
        filterAttachable.addFilter(mockFilter1);
        filterAttachable.addFilter(mockFilter2);
        // WHEN
        FilterReply result = filterAttachable.getFilterChainDecision("event");
        // THEN
        assertEquals(FilterReply.DENY, result);
        verify(mockFilter1, times(1)).decide("event");
        verify(mockFilter2, times(1)).decide("event");
    }

    @Test
    void whenAllFiltersNeutral_thenDecisionIsNeutral() {
        // GIVEN
        when(mockFilter1.decide("event")).thenReturn(FilterReply.NEUTRAL);
        when(mockFilter2.decide("event")).thenReturn(FilterReply.NEUTRAL);
        filterAttachable.addFilter(mockFilter1);
        filterAttachable.addFilter(mockFilter2);
        // WHEN
        FilterReply result = filterAttachable.getFilterChainDecision("event");
        // THEN
        assertEquals(FilterReply.NEUTRAL, result);
        verify(mockFilter1, times(1)).decide("event");
        verify(mockFilter2, times(1)).decide("event");
    }

    /**
     * Verifies that any exception thrown by an attached filter propagates out of
     * {@link FilterAttachableImpl#getFilterChainDecision(Object)} unchanged.
     *
     * @param description        a human‑readable description of the scenario
     * @param event               the event argument passed to the method under test
     * @param expectedException   the type of exception that should be thrown
     * @param mockConfigurator    a lambda that configures {@code mockFilter1} to throw the exception
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exceptionScenariosProvider")
    void test_getFilterChainDecision_exceptionScenarios(String description, String event, Class<? extends Throwable> expectedException, Consumer<Filter<String>> mockConfigurator) {
        // GIVEN – configure the mock to throw the required exception when decide(event) is invoked.
        mockConfigurator.accept(mockFilter1);
        filterAttachable.addFilter(mockFilter1);
        // WHEN / THEN – the exception must propagate unchanged.
        assertThrows(expectedException, () -> filterAttachable.getFilterChainDecision(event), () -> "Expected " + expectedException.getSimpleName() + " for scenario: " + description);
    }
}
