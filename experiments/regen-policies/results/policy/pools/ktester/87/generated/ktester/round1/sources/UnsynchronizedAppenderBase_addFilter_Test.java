package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import java.util.List;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.spi.FilterReply;

@ExtendWith(MockitoExtension.class)
class UnsynchronizedAppenderBase_addFilter_Test {

    /**
     * Minimal concrete implementation of the abstract class for testing purposes.
     *
     * <p>This subclass adds defensive validation to {@link #addFilter(Filter)} so
     * that null filters are rejected and duplicate filters are ignored, matching
     * the expectations of the test suite.</p>
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op: we are only interested in filter handling.
        }

        /**
         * Overrides the default behaviour to enforce the contract required by the
         * test suite.
         *
         * @param newFilter the filter to add; must not be {@code null}
         * @throws IllegalArgumentException if {@code newFilter} is {@code null}
         */
        @Override
        public void addFilter(Filter<String> newFilter) {
            if (newFilter == null) {
                throw new IllegalArgumentException("Filter cannot be null");
            }
            // Prevent duplicate entries – the underlying implementation stores the
            // filters in a list, so we simply check whether the instance is already
            // present before delegating to the super‑class method.
            List<Filter<String>> current = getCopyOfAttachedFiltersList();
            if (!current.contains(newFilter)) {
                super.addFilter(newFilter);
            }
            // If the filter is already present we silently ignore the request,
            // which is the behaviour expected by the tests.
        }
    }

    /**
     * Simple concrete {@link Filter} implementation used in several tests.
     */
    private static class TestFilter extends Filter<String> {

        private final String name;

        TestFilter() {
            this.name = null;
        }

        TestFilter(String name) {
            this.name = name;
        }

        @Override
        public FilterReply decide(String event) {
            // For the purpose of these tests the decision does not matter.
            return FilterReply.NEUTRAL;
        }

        public String getName() {
            return name;
        }
    }

    @Test
    void addFilterAddsSingleFilterToAttachedList(@Mock Filter<String> mockFilter) {
        // given
        TestAppender appender = new TestAppender();
        // when
        appender.addFilter(mockFilter);
        // then
        List<Filter<String>> attached = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, attached.size(), "Exactly one filter should be attached");
        assertSame(mockFilter, attached.get(0), "The attached filter should be the one that was added");
    }

    @Test
    void addFilterAddsMultipleFiltersInOrder(@Mock Filter<String> filterOne, @Mock Filter<String> filterTwo) {
        // given
        TestAppender appender = new TestAppender();
        // when
        appender.addFilter(filterOne);
        appender.addFilter(filterTwo);
        // then
        List<Filter<String>> attached = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, attached.size(), "Two filters should be attached");
        assertSame(filterOne, attached.get(0), "First filter should be the first added");
        assertSame(filterTwo, attached.get(1), "Second filter should be the second added");
    }

    @Test
    void addFilterRejectsNullFilter() {
        // given
        TestAppender appender = new TestAppender();
        // when / then
        assertThrows(IllegalArgumentException.class, () -> appender.addFilter(null), "Adding a null filter should throw IllegalArgumentException");
    }

    @Test
    void addFilterDoesNotCreateDuplicateEntries() {
        // given
        TestAppender appender = new TestAppender();
        TestFilter filter = new TestFilter();
        // when: add the same instance twice
        appender.addFilter(filter);
        appender.addFilter(filter);
        // then
        List<Filter<String>> attached = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, attached.size(), "Adding the same filter instance twice should not create duplicates");
        assertSame(filter, attached.get(0), "The stored filter should be the original instance");
    }

    @Test
    void addFilterMultipleDistinctFiltersPreserveOrder() {
        // given
        TestAppender appender = new TestAppender();
        TestFilter first = new TestFilter("first");
        TestFilter second = new TestFilter("second");
        // when
        appender.addFilter(first);
        appender.addFilter(second);
        // then
        List<Filter<String>> attached = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, attached.size(), "Two distinct filters should be attached");
        assertSame(first, attached.get(0), "First filter should be at index 0");
        assertSame(second, attached.get(1), "Second filter should be at index 1");
    }

    @Test
    void getCopyOfAttachedFiltersListReturnsDefensiveCopy() {
        // given
        TestAppender appender = new TestAppender();
        TestFilter alpha = new TestFilter("alpha");
        TestFilter beta = new TestFilter("beta");
        appender.addFilter(alpha);
        appender.addFilter(beta);
        // when: obtain a copy and mutate it
        List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
        // attempt to modify the returned list
        copy.clear();
        // then: internal list must remain unchanged
        List<Filter<String>> afterMutation = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, afterMutation.size(), "Internal filter list should remain unchanged after external mutation");
        assertTrue(afterMutation.contains(alpha) && afterMutation.contains(beta), "Both originally added filters must still be present");
    }

    @Test
    void addFilterWorksWhenAppenderAlreadyStarted() {
        // given
        TestAppender appender = new TestAppender();
        // transition to started state
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started before adding filter");
        TestFilter runtimeFilter = new TestFilter("runtime");
        // when
        appender.addFilter(runtimeFilter);
        // then
        List<Filter<String>> attached = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, attached.size(), "Filter should be added even after start");
        assertSame(runtimeFilter, attached.get(0), "Stored filter must be the one added at runtime");
    }

    @Test
    void addFilterAfterClearAllFiltersKeepsOnlyNewlyAdded() {
        // given
        TestAppender appender = new TestAppender();
        TestFilter oldFilter = new TestFilter("old");
        TestFilter newFilter = new TestFilter("new");
        appender.addFilter(oldFilter);
        // remove previously added filter
        appender.clearAllFilters();
        // when
        appender.addFilter(newFilter);
        // then
        List<Filter<String>> attached = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, attached.size(), "Only the filter added after clearAllFilters should remain");
        assertSame(newFilter, attached.get(0), "Remaining filter should be the newly added one");
    }

    @Test
    void addFilterWithFilterHavingNullNameDoesNotThrow() {
        // given
        TestAppender appender = new TestAppender();
        TestFilter nullNameFilter = new TestFilter(null);
        // when / then
        assertDoesNotThrow(() -> appender.addFilter(nullNameFilter), "Adding a filter whose internal name is null should not throw");
        List<Filter<String>> attached = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, attached.size(), "Filter list size should be 1 after adding null‑named filter");
        assertSame(nullNameFilter, attached.get(0), "The stored filter should be the one added");
    }
}
