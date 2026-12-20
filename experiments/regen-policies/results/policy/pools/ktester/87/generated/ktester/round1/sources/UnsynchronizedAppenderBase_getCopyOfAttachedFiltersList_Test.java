package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.filter.Filter;

@ExtendWith(MockitoExtension.class)
class UnsynchronizedAppenderBase_getCopyOfAttachedFiltersList_Test {

    private TestAppender<String> appender;

    /**
     * Concrete subclass used for testing the abstract {@link UnsynchronizedAppenderBase}.
     */
    private static class TestAppender<E> extends UnsynchronizedAppenderBase<E> {

        @Override
        protected void append(E eventObject) {
            // No‑op for testing purposes.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender<>();
    }

    @Test
    void getCopyOfAttachedFiltersList_ShouldReturnEmptyList_WhenNoFiltersAdded() {
        // Given: a freshly created appender (no filters added)
        // When
        List<Filter<String>> filters = appender.getCopyOfAttachedFiltersList();
        // Then
        assertNotNull(filters, "The returned list should never be null");
        assertTrue(filters.isEmpty(), "The filter list should be empty when no filters have been added");
    }

    @Test
    void getCopyOfAttachedFiltersList_ShouldReturnAllAddedFilters_InOrder(@Mock Filter<String> filter1, @Mock Filter<String> filter2) {
        // Given: two filters added to the appender
        appender.addFilter(filter1);
        appender.addFilter(filter2);
        // When
        List<Filter<String>> firstCopy = appender.getCopyOfAttachedFiltersList();
        // Then
        assertEquals(2, firstCopy.size(), "The list should contain exactly two filters");
        assertSame(filter1, firstCopy.get(0), "First filter should be the first one added");
        assertSame(filter2, firstCopy.get(1), "Second filter should be the second one added");
        // Verify that the returned list is a copy – mutating it does not affect the internal state
        firstCopy.remove(0);
        List<Filter<String>> secondCopy = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, secondCopy.size(), "Modifying the previously returned list must not change the internal filter collection");
        assertSame(filter1, secondCopy.get(0), "Internal order must remain unchanged after external modification");
    }

    @Test
    void getCopyOfAttachedFiltersList_ShouldReturnEmptyAfterClearAllFilters(@Mock Filter<String> filter) {
        // Given: a filter is added and then all filters are cleared
        appender.addFilter(filter);
        assertFalse(appender.getCopyOfAttachedFiltersList().isEmpty(), "Pre‑condition: list should contain the added filter");
        // When
        appender.clearAllFilters();
        // Then
        List<Filter<String>> filtersAfterClear = appender.getCopyOfAttachedFiltersList();
        assertNotNull(filtersAfterClear, "Returned list must never be null");
        assertTrue(filtersAfterClear.isEmpty(), "List should be empty after clearAllFilters() is invoked");
    }

    @Test
    void getCopyOfAttachedFiltersList_ShouldRemainUnchanged_WhenAppenderStateChangesAfterCopy(@Mock Filter<String> filter1, @Mock Filter<String> filter2) {
        // Given: a filter is added and a snapshot of the list is taken
        appender.addFilter(filter1);
        List<Filter<String>> snapshot = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, snapshot.size(), "Snapshot should contain the first filter");
        // When: a second filter is added after the snapshot
        appender.addFilter(filter2);
        // Then: the snapshot must still reflect the state at the time of copying
        assertEquals(1, snapshot.size(), "Snapshot must not be affected by later modifications");
        assertSame(filter1, snapshot.get(0), "Snapshot must still contain the original filter");
    }

    @Test
    void getCopyOfAttachedFiltersList_ShouldBeIndependentAcrossMultipleAppenderInstances(@Mock Filter<String> filterA, @Mock Filter<String> filterB) {
        // Given: two distinct appender instances
        TestAppender<String> appenderA = new TestAppender<>();
        TestAppender<String> appenderB = new TestAppender<>();
        // Add different filters to each appender
        appenderA.addFilter(filterA);
        appenderB.addFilter(filterB);
        // When: retrieve copies from both appenders
        List<Filter<String>> listA = appenderA.getCopyOfAttachedFiltersList();
        List<Filter<String>> listB = appenderB.getCopyOfAttachedFiltersList();
        // Then: each list should contain only its own filter
        assertEquals(1, listA.size(), "Appender A should have exactly one filter");
        assertSame(filterA, listA.get(0), "Appender A's filter should be filterA");
        assertEquals(1, listB.size(), "Appender B should have exactly one filter");
        assertSame(filterB, listB.get(0), "Appender B's filter should be filterB");
    }

    @Test
    void getCopyOfAttachedFiltersList_ShouldReturnNewInstanceEachCall() {
        // Given: no filters added (empty state)
        List<Filter<String>> first = appender.getCopyOfAttachedFiltersList();
        List<Filter<String>> second = appender.getCopyOfAttachedFiltersList();
        // Then: the two returned lists must be different objects
        assertNotSame(first, second, "Each call should return a new List instance");
        assertTrue(first.isEmpty() && second.isEmpty(), "Both lists should be empty");
    }
}
