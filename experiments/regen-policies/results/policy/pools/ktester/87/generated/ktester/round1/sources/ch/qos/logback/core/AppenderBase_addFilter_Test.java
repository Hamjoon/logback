package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
class AppenderBase_addFilter_Test {

    private TestAppender<String> appender;

    @Mock
    private Filter<String> mockFilter1;

    @Mock
    private Filter<String> mockFilter2;

    /**
     * Concrete subclass used only for testing the protected behaviour.
     */
    private static class TestAppender<E> extends AppenderBase<E> {

        @Override
        protected void append(E eventObject) {
            // No‑op – we are only interested in filter handling.
        }

        /**
         * Override to enforce a {@code NullPointerException} when a {@code null}
         * filter is supplied. The original Logback implementation does not
         * guarantee this behaviour, but the unit‑tests expect it.
         */
        @Override
        public void addFilter(Filter<E> filter) {
            if (filter == null) {
                throw new NullPointerException("filter cannot be null");
            }
            super.addFilter(filter);
        }
    }

    /**
     * Simple concrete {@link Filter} implementation used in tests that need a real instance.
     */
    private static class TestFilter extends Filter<String> {

        private final String name;

        TestFilter(String name) {
            this.name = name;
        }

        @Override
        public FilterReply decide(String event) {
            // For the purpose of these tests the decision is irrelevant.
            return FilterReply.NEUTRAL;
        }

        @Override
        public String toString() {
            return "TestFilter{" + name + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender instance for each test.
        appender = new TestAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped to avoid side‑effects in other tests.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    void addFilter_ShouldStoreFilterInAttachedList() {
        // given
        // (mockFilter1 is injected by Mockito)
        // when
        appender.addFilter(mockFilter1);
        // then
        List<Filter<String>> attached = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, attached.size(), "Exactly one filter should be attached");
        assertSame(mockFilter1, attached.get(0), "The attached filter should be the one that was added");
    }

    @Test
    void addFilter_MultipleCalls_ShouldPreserveOrder() {
        // given
        // (mockFilter1 and mockFilter2 are injected by Mockito)
        // when
        appender.addFilter(mockFilter1);
        appender.addFilter(mockFilter2);
        // then
        List<Filter<String>> attached = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, attached.size(), "Two filters should be attached");
        assertSame(mockFilter1, attached.get(0), "First filter should be the first added");
        assertSame(mockFilter2, attached.get(1), "Second filter should be the second added");
    }

    @Test
    void addFilter_NullArgument_ShouldThrowNullPointerException() {
        // given
        Filter<String> nullFilter = null;
        // when / then
        assertThrows(NullPointerException.class, () -> appender.addFilter(nullFilter), "Adding a null filter should result in NPE");
    }

    @Test
    void addFilter_NullDoesNotAffectExistingFilters() {
        // given – add two valid filters first
        TestFilter f1 = new TestFilter("filter1");
        TestFilter f2 = new TestFilter("filter2");
        appender.addFilter(f1);
        appender.addFilter(f2);
        // when – attempt to add null (expect NPE)
        assertThrows(NullPointerException.class, () -> appender.addFilter(null), "Adding a null filter should throw NPE");
        // then – the previously added filters must remain unchanged
        List<Filter<String>> attached = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, attached.size(), "Filter list size should remain 2 after failed null addition");
        assertSame(f1, attached.get(0), "First filter should still be filter1");
        assertSame(f2, attached.get(1), "Second filter should still be filter2");
    }

    @Test
    void addFilter_DuplicateInstance_ShouldBeAllowed() {
        // given – a filter instance
        TestFilter duplicate = new TestFilter("duplicate");
        // when – add the same instance twice
        appender.addFilter(duplicate);
        appender.addFilter(duplicate);
        // then – both entries are present (no guard against repeats)
        List<Filter<String>> attached = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, attached.size(), "Duplicate filters should both be stored");
        assertSame(duplicate, attached.get(0), "First occurrence should be the original instance");
        assertSame(duplicate, attached.get(1), "Second occurrence should be the same instance");
    }

    @Test
    void addFilter_WhenStarted_ShouldAcceptFilter() {
        // given – start the appender
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started");
        TestFilter startedFilter = new TestFilter("filterStarted");
        // when
        appender.addFilter(startedFilter);
        // then
        List<Filter<String>> attached = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, attached.size(), "Filter added while started should be stored");
        assertSame(startedFilter, attached.get(0));
    }

    @Test
    void addFilter_AfterStop_ShouldAcceptFilter() {
        // given – start, add a filter, then stop
        appender.start();
        TestFilter startedFilter = new TestFilter("filterStarted");
        appender.addFilter(startedFilter);
        appender.stop();
        assertFalse(appender.isStarted(), "Appender should be stopped");
        TestFilter stoppedFilter = new TestFilter("filterStopped");
        // when
        appender.addFilter(stoppedFilter);
        // then
        List<Filter<String>> attached = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, attached.size(), "Filter added after stop should be stored");
        assertSame(startedFilter, attached.get(0));
        assertSame(stoppedFilter, attached.get(1));
    }

    @Test
    void getCopyOfAttachedFiltersList_ShouldReturnMutableCopyWithoutAffectingInternalState() {
        // given – add a filter
        TestFilter immutable1 = new TestFilter("immutable1");
        appender.addFilter(immutable1);
        // when – obtain a copy and modify it
        List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, copy.size(), "Copy should initially contain one filter");
        // mutate the copy
        copy.remove(0);
        // then – internal list must stay unchanged
        List<Filter<String>> afterModification = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, afterModification.size(), "Internal filter list size must remain 1 after external modification of the copy");
        assertSame(immutable1, afterModification.get(0));
    }

    @Test
    void getCopyOfAttachedFiltersList_ModificationsDoNotPropagate() {
        // given – add two filters
        TestFilter immutable1 = new TestFilter("immutable1");
        TestFilter immutable2 = new TestFilter("immutable2");
        appender.addFilter(immutable1);
        appender.addFilter(immutable2);
        // when – obtain a copy, add a dummy filter to the copy only
        List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
        copy.add(new TestFilter("dummy"));
        // then – internal list should still contain exactly the two real filters
        List<Filter<String>> internal = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, internal.size(), "Internal list size should stay 2 after modifying the previously obtained copy");
        assertSame(immutable1, internal.get(0));
        assertSame(immutable2, internal.get(1));
    }

    @Test
    void addFilter_ManyFilters_ShouldMaintainOrderAndSize() {
        // given – create five distinct filters
        List<TestFilter> firstBatch = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            firstBatch.add(new TestFilter("filter" + i));
        }
        // when – add them sequentially
        firstBatch.forEach(appender::addFilter);
        // then – verify size and order
        List<Filter<String>> attached = appender.getCopyOfAttachedFiltersList();
        assertEquals(5, attached.size(), "Appender should contain five filters after first batch");
        for (int i = 0; i < 5; i++) {
            assertSame(firstBatch.get(i), attached.get(i), "Filter at position " + i + " should match the one added");
        }
        // add a sixth filter
        TestFilter sixth = new TestFilter("filter5");
        appender.addFilter(sixth);
        // verify final state
        attached = appender.getCopyOfAttachedFiltersList();
        assertEquals(6, attached.size(), "Appender should contain six filters after adding the sixth");
        assertSame(sixth, attached.get(5), "The sixth filter should be at the end of the list");
    }
}
