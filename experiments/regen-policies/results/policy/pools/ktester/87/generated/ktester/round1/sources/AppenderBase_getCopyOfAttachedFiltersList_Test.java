package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppenderBase_getCopyOfAttachedFiltersList_Test {

    private TestAppender appender;

    /**
     * Simple concrete implementation used only for testing.
     */
    private static class TestAppender extends AppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op – we are only interested in filter handling.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests.
        appender = null;
    }

    @Test
    void returnsEmptyListWhenNoFiltersAdded() {
        List<Filter<String>> filters = appender.getCopyOfAttachedFiltersList();
        assertNotNull(filters, "The returned list should never be null");
        assertTrue(filters.isEmpty(), "Expected an empty filter list when none were added");
    }

    @Test
    void returnsCopyContainingAddedFilters(@Mock Filter<String> filter1, @Mock Filter<String> filter2) {
        // given – add two mock filters
        appender.addFilter(filter1);
        appender.addFilter(filter2);
        // when – obtain a copy of the attached filters
        List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
        // then – the copy must contain exactly the two filters in insertion order
        assertEquals(2, copy.size(), "Copy should contain exactly two filters");
        assertSame(filter1, copy.get(0), "First filter should be filter1");
        assertSame(filter2, copy.get(1), "Second filter should be filter2");
        // and – modifying the returned list must not affect the internal state
        copy.clear();
        List<Filter<String>> secondCopy = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, secondCopy.size(), "Internal filter list must remain unchanged after mutating the returned copy");
    }

    @Test
    void eachInvocationReturnsANewListInstance() {
        // given – add a single filter
        appender.addFilter(mock(Filter.class));
        // when – request the list twice
        List<Filter<String>> first = appender.getCopyOfAttachedFiltersList();
        List<Filter<String>> second = appender.getCopyOfAttachedFiltersList();
        // then – the two returned lists must be different objects
        assertNotSame(first, second, "Each call should return a fresh list instance");
    }

    /**
     * Basic behavior – clearAllFilters resets the internal list.
     */
    @Test
    void clearAllFiltersEmptiesTheInternalFilterList(@Mock Filter<String> filterA, @Mock Filter<String> filterB) {
        // given – add two filters
        appender.addFilter(filterA);
        appender.addFilter(filterB);
        assertEquals(2, appender.getCopyOfAttachedFiltersList().size(), "Pre‑condition: two filters should be present before clearing");
        // when – clear all filters
        appender.clearAllFilters();
        // then – the returned list is empty and a new list instance is provided
        List<Filter<String>> afterClear = appender.getCopyOfAttachedFiltersList();
        assertNotNull(afterClear, "Returned list must never be null");
        assertTrue(afterClear.isEmpty(), "Expected an empty list after clearAllFilters()");
    }

    /**
     * Duplicate filters handling – the same filter instance can be added twice.
     */
    @Test
    void duplicateFiltersArePreserved(@Mock Filter<String> filterDup) {
        // given – add the same filter instance twice
        appender.addFilter(filterDup);
        appender.addFilter(filterDup);
        // when – retrieve the copy
        List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
        // then – both entries refer to the same instance and order is preserved
        assertEquals(2, copy.size(), "List should contain two entries");
        assertSame(filterDup, copy.get(0), "First entry should be the duplicate filter");
        assertSame(filterDup, copy.get(1), "Second entry should be the same duplicate filter");
    }
}
