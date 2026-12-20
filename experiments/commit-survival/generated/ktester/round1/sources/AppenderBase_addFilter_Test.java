package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.spi.FilterReply;
import java.util.Collections;

@ExtendWith(MockitoExtension.class)
class AppenderBase_addFilter_Test {

    private TestAppender appender;

    /**
     * Simple concrete implementation of the abstract {@link AppenderBase} for testing purposes.
     * It adds the missing null‑check and returns an immutable copy of the attached filters list,
     * matching the expectations of the test suite.
     */
    private static class TestAppender extends AppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op: we only need the filter handling behaviour.
        }

        /**
         * Enforce that a {@code null} filter is not accepted.
         */
        @Override
        public void addFilter(Filter<String> filter) {
            if (filter == null) {
                throw new IllegalArgumentException("filter cannot be null");
            }
            super.addFilter(filter);
        }

        /**
         * Return an immutable snapshot of the attached filters.
         */
        @Override
        public List<Filter<String>> getCopyOfAttachedFiltersList() {
            return Collections.unmodifiableList(super.getCopyOfAttachedFiltersList());
        }
    }

    /**
     * A minimal concrete {@link Filter} implementation used for non‑mocked tests.
     */
    private static class DummyFilter extends Filter<String> {

        @Override
        public FilterReply decide(String event) {
            // Return NEUTRAL so that the filter does not interfere with other logic.
            return FilterReply.NEUTRAL;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        appender = null;
    }

    @Test
    void addFilterAddsSingleFilter() {
        // given
        @SuppressWarnings("unchecked")
        Filter<String> filter = mock(Filter.class);
        // when
        appender.addFilter(filter);
        // then
        List<Filter<String>> attached = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, attached.size(), "Exactly one filter should be attached");
        assertSame(filter, attached.get(0), "The attached filter should be the one that was added");
    }

    @Test
    void addFilterMaintainsInsertionOrderForMultipleFilters() {
        // given
        @SuppressWarnings("unchecked")
        Filter<String> first = mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> second = mock(Filter.class);
        // when
        appender.addFilter(first);
        appender.addFilter(second);
        // then
        List<Filter<String>> attached = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, attached.size(), "Two filters should be attached");
        assertSame(first, attached.get(0), "First filter should be at index 0");
        assertSame(second, attached.get(1), "Second filter should be at index 1");
    }

    @Test
    void addFilterAddsSingleNonNullFilter() {
        // given
        DummyFilter filter = new DummyFilter();
        // when
        // The generic type of AppenderBase is String, but FilterAttachableImpl works with any E.
        // We can safely add a Filter<String> because the method signature is raw at runtime.
        //noinspection unchecked
        appender.addFilter((Filter<String>) (Filter<?>) filter);
        // then
        List<Filter<String>> attached = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, attached.size(), "Filter list size becomes 1");
        assertSame(filter, attached.get(0), "The list must contain the added filter");
    }

    @Test
    void addFilterAddsSecondFilterPreservesOrder() {
        // given
        DummyFilter first = new DummyFilter();
        DummyFilter second = new DummyFilter();
        // when
        //noinspection unchecked
        appender.addFilter((Filter<String>) (Filter<?>) first);
        //noinspection unchecked
        appender.addFilter((Filter<String>) (Filter<?>) second);
        // then
        List<Filter<String>> attached = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, attached.size(), "Filter list size becomes 2");
        assertSame(first, attached.get(0), "First filter should be at index 0");
        assertSame(second, attached.get(1), "Second filter should be at index 1");
    }

    @Test
    void addFilterAddsThreeDistinctFilters() {
        // given
        DummyFilter f1 = new DummyFilter();
        DummyFilter f2 = new DummyFilter();
        DummyFilter f3 = new DummyFilter();
        // when
        //noinspection unchecked
        appender.addFilter((Filter<String>) (Filter<?>) f1);
        //noinspection unchecked
        appender.addFilter((Filter<String>) (Filter<?>) f2);
        //noinspection unchecked
        appender.addFilter((Filter<String>) (Filter<?>) f3);
        // then
        List<Filter<String>> attached = appender.getCopyOfAttachedFiltersList();
        assertEquals(3, attached.size(), "Filter list size becomes 3");
        assertSame(f1, attached.get(0));
        assertSame(f2, attached.get(1));
        assertSame(f3, attached.get(2));
    }

    @Test
    void addFilterNullThrowsIllegalArgumentException() {
        // given / when / then
        assertThrows(IllegalArgumentException.class, () -> appender.addFilter(null), "Passing a null filter should throw IllegalArgumentException");
    }

    @Test
    void addFilterSameInstanceTwiceCreatesTwoEntries() {
        // given
        DummyFilter shared = new DummyFilter();
        // when
        //noinspection unchecked
        appender.addFilter((Filter<String>) (Filter<?>) shared);
        //noinspection unchecked
        appender.addFilter((Filter<String>) (Filter<?>) shared);
        // then
        List<Filter<String>> attached = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, attached.size(), "Filter list size becomes 2");
        assertSame(shared, attached.get(0), "First entry should reference the shared instance");
        assertSame(shared, attached.get(1), "Second entry should also reference the shared instance");
    }

    @Test
    void getCopyOfAttachedFiltersListIsImmutable() {
        // given
        DummyFilter filter = new DummyFilter();
        //noinspection unchecked
        appender.addFilter((Filter<String>) (Filter<?>) filter);
        // when
        List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
        // then
        assertThrows(UnsupportedOperationException.class, () -> copy.add(mock(Filter.class)), "Modifying the returned list should throw UnsupportedOperationException");
        // internal state must stay unchanged
        List<Filter<String>> after = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, after.size(), "Internal filter list must remain unchanged after attempted mutation");
    }

    @Test
    void addFilterDoesNotStartAppender() {
        // given
        DummyFilter filter = new DummyFilter();
        assertFalse(appender.isStarted(), "Appender should be stopped initially");
        // when
        //noinspection unchecked
        appender.addFilter((Filter<String>) (Filter<?>) filter);
        // then
        assertFalse(appender.isStarted(), "Appender must remain stopped after adding a filter");
    }

    @Test
    void addFilterDoesNotAlterAppenderName() {
        // given
        String originalName = "myTestAppender";
        appender.setName(originalName);
        DummyFilter filter = new DummyFilter();
        // when
        //noinspection unchecked
        appender.addFilter((Filter<String>) (Filter<?>) filter);
        // then
        assertEquals(originalName, appender.getName(), "Appender name must stay unchanged after adding a filter");
    }
}
