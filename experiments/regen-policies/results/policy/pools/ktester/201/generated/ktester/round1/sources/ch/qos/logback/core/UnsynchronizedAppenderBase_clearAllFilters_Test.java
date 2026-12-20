package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UnsynchronizedAppenderBase_clearAllFilters_Test {

    private TestAppender appender;

    @Mock
    private Filter<String> mockFilter;

    /**
     * Simple concrete implementation of {@link UnsynchronizedAppenderBase}
     * required because the class under test is abstract.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op – we only test filter handling.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
        // The appender does not need to be started for filter manipulation.
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure a clean state for the next test.
        appender.stop();
        appender = null;
    }

    private static Stream<Integer> filterCountsProvider() {
        return Stream.of(0, 1, 2, 3, 5);
    }

    @Test
    void clearAllFilters_removesPreviouslyAddedFilters() {
        // given: a filter is attached to the appender
        appender.addFilter(mockFilter);
        List<Filter<String>> beforeClear = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, beforeClear.size(), "There should be exactly one filter before clearing.");
        // when: clearAllFilters is invoked
        appender.clearAllFilters();
        // then: the internal filter list must be empty
        List<Filter<String>> afterClear = appender.getCopyOfAttachedFiltersList();
        assertTrue(afterClear.isEmpty(), "Filter list should be empty after clearAllFilters.");
    }

    @Test
    void clearAllFilters_onAppenderWithNoFiltersDoesNotThrow() {
        // given: an appender with no filters attached
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "Pre‑condition: filter list must be empty.");
        // when / then: calling clearAllFilters should not raise any exception
        assertDoesNotThrow(() -> appender.clearAllFilters(), "clearAllFilters should be safe to call when no filters are present.");
    }

    @Test
    void clearAllFilters_multipleFiltersAreAllRemoved() {
        // given: three distinct mock filters
        Filter<String> f1 = mock(Filter.class);
        Filter<String> f2 = mock(Filter.class);
        Filter<String> f3 = mock(Filter.class);
        appender.addFilter(f1);
        appender.addFilter(f2);
        appender.addFilter(f3);
        assertEquals(3, appender.getCopyOfAttachedFiltersList().size(), "Pre‑condition: three filters must be attached.");
        // when
        appender.clearAllFilters();
        // then
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "All filters should be removed after clearAllFilters.");
    }

    @Test
    void clearAllFilters_isIdempotentWhenCalledTwice() {
        // given: two filters attached
        appender.addFilter(mock(Filter.class));
        appender.addFilter(mock(Filter.class));
        assertEquals(2, appender.getCopyOfAttachedFiltersList().size(), "Pre‑condition: two filters must be attached.");
        // when: clear twice
        appender.clearAllFilters();
        // second call should have no adverse effect
        appender.clearAllFilters();
        // then
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "Filter list should remain empty after a second clearAllFilters call.");
    }

    @Test
    void clearAllFilters_doesNotModifyAppenderName() {
        // given: a name is set and a filter added
        appender.setName("TestAppender");
        appender.addFilter(mockFilter);
        assertEquals("TestAppender", appender.getName(), "Pre‑condition: name must be set.");
        // when
        appender.clearAllFilters();
        // then
        assertEquals("TestAppender", appender.getName(), "clearAllFilters must not change the appender name.");
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "Filter list should be empty after clearing.");
    }

    @Test
    void clearAllFilters_resultsInNeutralFilterChainDecision() {
        // given: a filter that would normally ACCEPT, then cleared
        Filter<String> acceptingFilter = mock(Filter.class);
        // No stubbing needed – the filter will be cleared before any decision is made.
        appender.addFilter(acceptingFilter);
        // now the chain is empty
        appender.clearAllFilters();
        // when
        FilterReply decision = appender.getFilterChainDecision("anyEvent");
        // then
        assertEquals(FilterReply.NEUTRAL, decision, "With no filters attached the chain decision must be NEUTRAL.");
    }

    @Test
    void clearAllFilters_allowsReAddingFiltersAfterClear() {
        // given: two filters added and then cleared
        Filter<String> f1 = mock(Filter.class);
        Filter<String> f2 = mock(Filter.class);
        appender.addFilter(f1);
        appender.addFilter(f2);
        appender.clearAllFilters();
        // when: a new third filter is added
        Filter<String> f3 = mock(Filter.class);
        appender.addFilter(f3);
        // then: only the third filter is present
        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, list.size(), "Exactly one filter should be present after re‑adding.");
        assertSame(f3, list.get(0), "The remaining filter must be the newly added one.");
    }

    @Test
    void clearAllFilters_doesNotAffectStartedState_whenStarted() {
        // given: appender started and a filter attached
        appender.start();
        assertTrue(appender.isStarted(), "Pre‑condition: appender must be started.");
        appender.addFilter(mockFilter);
        // when
        appender.clearAllFilters();
        // then
        assertTrue(appender.isStarted(), "clearAllFilters must not change the started flag when the appender is running.");
    }

    @Test
    void clearAllFilters_afterAppenderStoppedKeepsStoppedStateAndEmptiesFilters() {
        // given: start, add filter, then stop
        appender.start();
        appender.addFilter(mockFilter);
        appender.stop();
        assertFalse(appender.isStarted(), "Pre‑condition: appender must be stopped.");
        assertFalse(appender.getCopyOfAttachedFiltersList().isEmpty(), "Pre‑condition: filter list must contain a filter before clearing.");
        // when
        appender.clearAllFilters();
        // then
        assertFalse(appender.isStarted(), "clearAllFilters must not start a stopped appender.");
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "Filter list should be empty after clearing on a stopped appender.");
    }

    @Test
    void clearAllFilters_doesNotAffectPreviouslyObtainedCopy() {
        // given: a filter attached and a snapshot taken
        appender.addFilter(mockFilter);
        List<Filter<String>> snapshot = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, snapshot.size(), "Pre‑condition: snapshot must contain the filter.");
        // when
        appender.clearAllFilters();
        List<Filter<String>> afterClear = appender.getCopyOfAttachedFiltersList();
        // then
        assertEquals(1, snapshot.size(), "The previously obtained list must remain unchanged (snapshot semantics).");
        assertTrue(afterClear.isEmpty(), "A new call after clearing must return an empty list.");
    }

    @Test
    void clearAllFilters_allowsNewFilterDecisionToTakeEffect() {
        // given: first filter (no stubbing needed) added and then cleared
        Filter<String> denyFilter = mock(Filter.class);
        appender.addFilter(denyFilter);
        appender.clearAllFilters();
        // when: add a new filter that returns ACCEPT
        Filter<String> acceptFilter = mock(Filter.class);
        when(acceptFilter.decide(anyString())).thenReturn(FilterReply.ACCEPT);
        appender.addFilter(acceptFilter);
        // then: decision must be ACCEPT (the only filter in the chain)
        FilterReply decision = appender.getFilterChainDecision("event");
        assertEquals(FilterReply.ACCEPT, decision, "After clearing, the new filter's decision should be the one returned.");
    }

    @ParameterizedTest
    @MethodSource("filterCountsProvider")
    void clearAllFilters_removesAllFilters_ForVariousCounts(int count) {
        // given: attach 'count' distinct mock filters
        for (int i = 0; i < count; i++) {
            appender.addFilter(mock(Filter.class));
        }
        assertEquals(count, appender.getCopyOfAttachedFiltersList().size(), "Pre‑condition: expected number of filters attached.");
        // when
        appender.clearAllFilters();
        // then
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "All filters must be removed irrespective of the initial count.");
    }
}
