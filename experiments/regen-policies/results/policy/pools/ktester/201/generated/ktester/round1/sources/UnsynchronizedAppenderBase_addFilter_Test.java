package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;

@ExtendWith(MockitoExtension.class)
class UnsynchronizedAppenderBase_addFilter_Test {

    private TestAppender appender;

    /**
     * Concrete subclass used only for testing the abstract base class.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op: this test does not exercise actual appending.
        }
    }

    /**
     * Simple {@link Filter} implementation used in the tests.
     */
    private static class TestFilter extends Filter<String> {

        private final String name;

        TestFilter(String name) {
            this.name = name;
        }

        @Override
        public FilterReply decide(String event) {
            // For the purpose of these tests the decision does not matter.
            return FilterReply.NEUTRAL;
        }

        @Override
        public String toString() {
            return "TestFilter{" + name + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
    }

    @Test
    void addFilter_shouldStoreFilterInAttachedList(@Mock Filter<String> mockFilter) {
        // GIVEN: an appender with no filters attached (default state)
        // WHEN: a filter is added via the public API
        appender.addFilter(mockFilter);
        // THEN: the filter appears in the copy‑of‑attached‑filters list
        List<Filter<String>> attachedFilters = appender.getCopyOfAttachedFiltersList();
        assertNotNull(attachedFilters, "The returned filter list should not be null");
        assertEquals(1, attachedFilters.size(), "Exactly one filter should be attached after a single addFilter call");
        assertTrue(attachedFilters.contains(mockFilter), "The attached filter list should contain the filter that was added");
    }

    @Test
    void addFilter_multipleCalls_accumulatesFilters(@Mock Filter<String> filter1, @Mock Filter<String> filter2) {
        // GIVEN: an appender with no filters
        // WHEN: two different filters are added
        appender.addFilter(filter1);
        appender.addFilter(filter2);
        // THEN: both filters are present in the order they were added
        List<Filter<String>> attachedFilters = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, attachedFilters.size(), "Two filters should be attached after two addFilter calls");
        assertEquals(filter1, attachedFilters.get(0), "First filter should be the first one added");
        assertEquals(filter2, attachedFilters.get(1), "Second filter should be the second one added");
    }

    @Test
    void addSingleNonNullFilter_storesItInInternalList() {
        // GIVEN
        TestFilter filter = new TestFilter("filter1");
        // WHEN
        appender.addFilter(filter);
        // THEN
        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, list.size(), "Filter list size = 1");
        assertSame(filter, list.get(0), "List must contain the exact filter instance added");
    }

    @Test
    void addMultipleFilters_preservesInsertionOrder() {
        // GIVEN
        TestFilter first = new TestFilter("first");
        TestFilter second = new TestFilter("second");
        TestFilter third = new TestFilter("third");
        // WHEN
        appender.addFilter(first);
        appender.addFilter(second);
        appender.addFilter(third);
        // THEN
        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(3, list.size(), "Filter list size = 3");
        assertEquals(first, list.get(0), "First filter should be at index 0");
        assertEquals(second, list.get(1), "Second filter should be at index 1");
        assertEquals(third, list.get(2), "Third filter should be at index 2");
    }

    @Test
    void addNullFilter_throwsNullPointerException() {
        // GIVEN a null reference
        Filter<String> nullFilter = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> appender.addFilter(nullFilter), "Passing null to addFilter should throw NullPointerException");
    }

    @Test
    void addFilterAfterStart_isAccepted() {
        // GIVEN: start the appender first
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started");
        TestFilter filter = new TestFilter("afterStart");
        // WHEN
        appender.addFilter(filter);
        // THEN
        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, list.size(), "Filter list size = 1 after adding post‑start");
        assertSame(filter, list.get(0), "The added filter must be present");
    }

    @Test
    void duplicateFilterInstances_areBothStored() {
        // GIVEN
        TestFilter duplicate = new TestFilter("duplicate");
        // WHEN: add the same instance twice
        appender.addFilter(duplicate);
        appender.addFilter(duplicate);
        // THEN
        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, list.size(), "Filter list size = 2 when duplicate added twice");
        assertSame(duplicate, list.get(0), "First entry should be the duplicate instance");
        assertSame(duplicate, list.get(1), "Second entry should also be the same instance");
    }

    @Test
    void addFilterAfterStop_isAccepted() {
        // GIVEN: start then stop the appender
        appender.start();
        appender.stop();
        assertFalse(appender.isStarted(), "Appender should be stopped");
        TestFilter filter = new TestFilter("afterStop");
        // WHEN
        appender.addFilter(filter);
        // THEN
        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, list.size(), "Filter list size = 1 after adding post‑stop");
        assertSame(filter, list.get(0), "The added filter must be present");
    }

    @Test
    void clearAllFilters_thenAddNewFilter_resultsInSingleNewFilter() {
        // GIVEN: add two filters, clear them, then add a new one
        TestFilter old1 = new TestFilter("old1");
        TestFilter old2 = new TestFilter("old2");
        appender.addFilter(old1);
        appender.addFilter(old2);
        assertEquals(2, appender.getCopyOfAttachedFiltersList().size(), "Pre‑condition: two filters should be attached");
        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "All filters should be cleared");
        TestFilter newFilter = new TestFilter("postClear");
        // WHEN
        appender.addFilter(newFilter);
        // THEN
        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, list.size(), "Only the newly added filter should remain");
        assertSame(newFilter, list.get(0), "The remaining filter must be the one added after clear");
    }

    @Test
    void getCopyOfAttachedFiltersList_returnsDefensiveCopy() {
        // GIVEN: a single filter attached
        TestFilter filter = new TestFilter("copyIsolation");
        appender.addFilter(filter);
        List<Filter<String>> firstCopy = appender.getCopyOfAttachedFiltersList();
        // WHEN: modify the returned list
        firstCopy.remove(0);
        // THEN: the internal list inside the appender must stay unchanged
        List<Filter<String>> secondCopy = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, secondCopy.size(), "Internal filter list size should remain 1 after external modification");
        assertSame(filter, secondCopy.get(0), "The internal list must still contain the original filter instance");
    }
}
