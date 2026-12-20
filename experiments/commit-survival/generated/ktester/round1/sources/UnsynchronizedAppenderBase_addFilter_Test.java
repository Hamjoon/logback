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
import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
class UnsynchronizedAppenderBase_addFilter_Test {

    private TestAppender appender;

    @Mock
    private Filter<String> mockFilter;

    /**
     * Concrete implementation of the abstract class for testing purposes.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op – we only need the filter handling behaviour.
        }
    }

    /**
     * Simple concrete {@link Filter} implementation used in most test cases.
     */
    private static class TestFilter extends Filter<String> {

        private final String id;

        TestFilter(String id) {
            this.id = id;
        }

        @Override
        public FilterReply decide(String event) {
            return FilterReply.NEUTRAL;
        }

        @Override
        public String toString() {
            return "TestFilter{id='" + id + "'}";
        }
    }

    /**
     * Subclass of {@link Filter} that overrides {@code decide} to return {@link FilterReply#DENY}.
     */
    private static class CustomDecisionFilter extends Filter<String> {

        private final String id;

        CustomDecisionFilter(String id) {
            this.id = id;
        }

        @Override
        public FilterReply decide(String event) {
            return FilterReply.DENY;
        }

        @Override
        public String toString() {
            return "CustomDecisionFilter{id='" + id + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender instance before each test.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side effects.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    void addFilterAddsFilterToAttachedList() {
        // given: the appender has no filters attached
        List<Filter<String>> before = appender.getCopyOfAttachedFiltersList();
        assertTrue(before.isEmpty(), "Pre‑condition: filter list should be empty");
        // when: a filter is added
        appender.addFilter(mockFilter);
        // then: the filter list contains exactly the added filter
        List<Filter<String>> after = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, after.size(), "Filter list size should be 1 after adding a filter");
        assertSame(mockFilter, after.get(0), "The filter in the list should be the one that was added");
    }

    @Test
    void addMultipleFiltersPreservesOrder() {
        // given
        Filter<String> secondFilter = mock(Filter.class);
        appender.addFilter(mockFilter);
        // when
        appender.addFilter(secondFilter);
        // then
        List<Filter<String>> filters = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, filters.size(), "Two filters should be present");
        assertSame(mockFilter, filters.get(0), "First filter should be the first added");
        assertSame(secondFilter, filters.get(1), "Second filter should be the second added");
    }

    @Test
    void addFilter_singleNonNullFilter() {
        // description: Adds a single non‑null filter to a fresh instance and verifies storage.
        TestFilter filter = new TestFilter("A");
        appender.addFilter(filter);
        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, list.size(), "Filter list size should be 1 after adding a single filter");
        assertSame(filter, list.get(0), "The stored filter should be the one that was added");
    }

    @Test
    void addFilter_multipleFiltersPreserveInsertionOrder() {
        // description: Adds three filters sequentially and checks order preservation.
        TestFilter first = new TestFilter("first");
        TestFilter second = new TestFilter("second");
        TestFilter third = new TestFilter("third");
        appender.addFilter(first);
        appender.addFilter(second);
        appender.addFilter(third);
        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(3, list.size(), "Filter list size should be 3 after adding three filters");
        assertSame(first, list.get(0), "First filter should be at index 0");
        assertSame(second, list.get(1), "Second filter should be at index 1");
        assertSame(third, list.get(2), "Third filter should be at index 2");
    }

    @Test
    void addFilter_nullFilterIsIgnored() {
        // description: Adding null should not throw and should leave the list unchanged.
        List<Filter<String>> before = appender.getCopyOfAttachedFiltersList();
        assertTrue(before.isEmpty(), "Pre‑condition: list should start empty");
        // act: add a null filter
        assertDoesNotThrow(() -> appender.addFilter(null), "Adding null must not throw");
        List<Filter<String>> after = appender.getCopyOfAttachedFiltersList();
        assertTrue(after.isEmpty(), "Filter list must remain empty after adding null");
    }

    @Test
    void addFilter_immutabilityOfReturnedList() {
        // description: Modifying the returned list does not affect the internal collection.
        TestFilter filter = new TestFilter("X");
        appender.addFilter(filter);
        List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, copy.size(), "Copy should contain the added filter");
        // mutate the copy
        copy.clear();
        // fetch a fresh copy and verify internal state unchanged
        List<Filter<String>> fresh = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, fresh.size(), "Internal list must still contain the filter after external modification");
        assertSame(filter, fresh.get(0), "The remaining filter should be the original instance");
    }

    @Test
    void addFilter_duplicateFilterInstance() {
        // description: Adding the same filter instance twice should store both references.
        TestFilter duplicate = new TestFilter("dup");
        appender.addFilter(duplicate);
        appender.addFilter(duplicate);
        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, list.size(), "List size should be 2 after adding duplicate twice");
        assertSame(duplicate, list.get(0), "First entry should be the duplicate instance");
        assertSame(duplicate, list.get(1), "Second entry should also be the same duplicate instance");
    }

    @Test
    void addFilter_afterClearAllFilters() {
        // description: Clear filters then add another; only the new one should remain.
        TestFilter first = new TestFilter("first");
        TestFilter second = new TestFilter("second");
        appender.addFilter(first);
        // reset internal collection
        appender.clearAllFilters();
        appender.addFilter(second);
        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, list.size(), "After clearAllFilters, only one filter should be present");
        assertSame(second, list.get(0), "The remaining filter should be the second one added");
    }

    @Test
    void addFilter_whenAppenderStarted() {
        // description: Adding a filter while the appender is started must not affect the started flag.
        appender.start();
        assertTrue(appender.isStarted(), "Pre‑condition: appender must be started");
        TestFilter filter = new TestFilter("whileStarted");
        appender.addFilter(filter);
        assertTrue(appender.isStarted(), "Appender should remain started after adding a filter");
        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, list.size(), "Filter should be stored even when appender is started");
        assertSame(filter, list.get(0), "Stored filter must be the one that was added");
    }

    @Test
    void addFilter_manyFiltersOrderPreservation() {
        // description: Add ten distinct filters and verify order.
        List<TestFilter> expected = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            TestFilter f = new TestFilter("F" + i);
            expected.add(f);
            appender.addFilter(f);
        }
        List<Filter<String>> actual = appender.getCopyOfAttachedFiltersList();
        assertEquals(10, actual.size(), "Filter list size should be 10 after adding ten filters");
        for (int i = 0; i < 10; i++) {
            assertSame(expected.get(i), actual.get(i), "Filter at index " + i + " should match the one added");
        }
    }

    @Test
    void addFilter_subclassFilterHandling() {
        // description: Ensure that a subclass of Filter is accepted and stored.
        CustomDecisionFilter custom = new CustomDecisionFilter("custom");
        appender.addFilter(custom);
        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, list.size(), "List should contain exactly one filter");
        assertSame(custom, list.get(0), "Stored filter must be the CustomDecisionFilter instance");
    }
}
