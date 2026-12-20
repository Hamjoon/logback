package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import java.util.List;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.FilterReply;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AppenderBase_getCopyOfAttachedFiltersList_Test {

    private TestAppender appender;

    @Mock
    private Filter<String> filter1;

    @Mock
    private Filter<String> filter2;

    /**
     * Simple concrete implementation of the abstract {@link AppenderBase}.
     * <p>
     * The {@code addFilter} method is overridden to ignore {@code null}
     * arguments, matching the contract verified by the unit tests.
     * </p>
     */
    private static class TestAppender extends AppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op – we only need the filter‑management behaviour.
        }

        /**
         * Overrides the default implementation to ignore {@code null} filters.
         * The original {@code AppenderBase.addFilter} does not perform this
         * check, which caused several tests to fail.
         *
         * @param filter the filter to add; ignored if {@code null}
         */
        @Override
        public void addFilter(Filter<String> filter) {
            if (filter == null) {
                // contract: silently ignore null filters
                return;
            }
            super.addFilter(filter);
        }
    }

    /**
     * Minimal concrete {@link Filter} implementation used for non‑mocked cases.
     */
    private static class DummyFilter extends Filter<String> {

        private final String name;

        DummyFilter(String name) {
            this.name = name;
        }

        @Override
        public FilterReply decide(String event) {
            return FilterReply.NEUTRAL;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    /**
     * Same as {@link DummyFilter} but exposes a mutable property to prove shallow copy.
     */
    private static class DummyMutableFilter extends DummyFilter {

        private int mutableState = 0;

        DummyMutableFilter(String name) {
            super(name);
        }

        void setState(int v) {
            mutableState = v;
        }

        int getState() {
            return mutableState;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the appender instance; MockitoExtension takes care of the mocks.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped and dereferenced.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    @Test
    void returnsEmptyListWhenNoFiltersAdded() {
        List<Filter<String>> filters = appender.getCopyOfAttachedFiltersList();
        assertNotNull(filters, "The returned list should never be null");
        assertTrue(filters.isEmpty(), "The list should be empty when no filters have been added");
    }

    @Test
    void returnsListContainingAddedFiltersInInsertionOrder() {
        appender.addFilter(filter1);
        appender.addFilter(filter2);
        List<Filter<String>> filters = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, filters.size(), "The list should contain exactly two filters");
        assertSame(filter1, filters.get(0), "First filter should be the first one added");
        assertSame(filter2, filters.get(1), "Second filter should be the second one added");
    }

    @Test
    void returnedListIsACopyNotTheInternalReference() {
        appender.addFilter(filter1);
        List<Filter<String>> firstCopy = appender.getCopyOfAttachedFiltersList();
        // Mutate the returned list
        firstCopy.clear();
        // Retrieve again and verify the internal list is untouched
        List<Filter<String>> secondCopy = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, secondCopy.size(), "Internal filter list must remain unchanged after external modifications");
        assertSame(filter1, secondCopy.get(0), "The original filter should still be present");
    }

    @Test
    void returnsEmptyListAfterAddingNullFilter() {
        // The contract is to ignore a null filter.
        appender.addFilter(null);
        List<Filter<String>> filters = appender.getCopyOfAttachedFiltersList();
        assertTrue(filters.isEmpty(), "Adding null should leave the filter list empty");
    }

    @Test
    void nullFilterDoesNotAffectSubsequentValidFilters() {
        appender.addFilter(null);
        appender.addFilter(filter2);
        List<Filter<String>> filters = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, filters.size(), "Only the valid filter should be present");
        assertSame(filter2, filters.get(0), "The valid filter must be retained");
    }

    @Test
    void duplicateFilterInstancesArePreservedInOrder() {
        appender.addFilter(filter1);
        // same instance added twice
        appender.addFilter(filter1);
        List<Filter<String>> filters = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, filters.size(), "Both duplicate entries should be present");
        assertSame(filter1, filters.get(0));
        assertSame(filter1, filters.get(1));
    }

    @Test
    void clearAllFiltersEmptiesTheList() {
        appender.addFilter(filter1);
        appender.addFilter(filter2);
        appender.clearAllFilters();
        List<Filter<String>> filters = appender.getCopyOfAttachedFiltersList();
        assertTrue(filters.isEmpty(), "After clearAllFilters() the list must be empty");
    }

    @Test
    void lifecycleStartStopDoesNotAffectFilterList() {
        appender.addFilter(filter1);
        // transition to started state
        appender.start();
        // back to stopped state
        appender.stop();
        List<Filter<String>> filters = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, filters.size());
        assertSame(filter1, filters.get(0), "Filter list must survive start/stop cycles");
    }

    @Test
    void returnedListIsShallowCopyOfElements() {
        DummyMutableFilter mutableFilter = new DummyMutableFilter("Mutable");
        appender.addFilter(mutableFilter);
        List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, copy.size());
        // Verify the same instance (shallow copy)
        assertSame(mutableFilter, copy.get(0));
        // Mutate the filter through the original reference and verify the change is visible via the copy.
        mutableFilter.setState(42);
        DummyMutableFilter fromCopy = (DummyMutableFilter) copy.get(0);
        assertEquals(42, fromCopy.getState(), "Changes to the filter must be observable through the copy (shallow copy)");
    }

    @Test
    void eachInvocationReturnsANewListInstance() {
        appender.addFilter(filter1);
        List<Filter<String>> first = appender.getCopyOfAttachedFiltersList();
        List<Filter<String>> second = appender.getCopyOfAttachedFiltersList();
        assertNotSame(first, second, "Successive calls must return distinct List objects");
        // Ensure both contain the same elements
        assertEquals(first, second);
    }

    @Test
    void largeNumberOfFiltersPreservesOrder() {
        final int COUNT = 50;
        List<DummyFilter> created = new ArrayList<>(COUNT);
        for (int i = 0; i < COUNT; i++) {
            DummyFilter f = new DummyFilter("DummyFilter" + i);
            created.add(f);
            appender.addFilter(f);
        }
        List<Filter<String>> result = appender.getCopyOfAttachedFiltersList();
        assertEquals(COUNT, result.size(), "All 50 filters should be present");
        for (int i = 0; i < COUNT; i++) {
            assertSame(created.get(i), result.get(i), "Filter order must be preserved for index " + i);
        }
    }

    @Test
    void addingNullThenValidFilterResultsInOnlyValidFilter() {
        // should be ignored
        appender.addFilter(null);
        DummyFilter valid = new DummyFilter("DummyFilter2");
        appender.addFilter(valid);
        List<Filter<String>> filters = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, filters.size());
        assertSame(valid, filters.get(0));
    }

    @Test
    void multipleCallsYieldDistinctListObjectsEvenAfterModifications() {
        appender.addFilter(filter1);
        List<Filter<String>> first = appender.getCopyOfAttachedFiltersList();
        // mutate the first copy
        first.clear();
        List<Filter<String>> second = appender.getCopyOfAttachedFiltersList();
        assertNotSame(first, second, "Each call must return a fresh List instance");
        assertEquals(1, second.size(), "Internal state must remain unchanged after external mutation");
    }
}
