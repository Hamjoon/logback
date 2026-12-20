package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.spi.FilterReply;

@ExtendWith(MockitoExtension.class)
class AppenderBase_addFilter_Test {

    private TestAppender appender;

    /**
     * Minimal concrete implementation of {@link AppenderBase} used only for testing.
     */
    private static class TestAppender extends AppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op – we are only interested in filter handling.
        }
    }

    /**
     * Simple filter that always returns {@link FilterReply#ACCEPT}.
     */
    private static class AlwaysAcceptFilter extends Filter<String> {

        @Override
        public FilterReply decide(String event) {
            return FilterReply.ACCEPT;
        }
    }

    /**
     * Filter that first returns {@code DENY} then {@code ACCEPT} on subsequent calls.
     */
    private static class DenyThenAcceptFilter extends Filter<String> {

        private boolean firstCall = true;

        @Override
        public FilterReply decide(String event) {
            if (firstCall) {
                firstCall = false;
                return FilterReply.DENY;
            }
            return FilterReply.ACCEPT;
        }
    }

    /**
     * Filter whose {@code decide} method throws a RuntimeException.
     */
    private static class ExceptionThrowingFilter extends Filter<String> {

        @Override
        public FilterReply decide(String event) {
            throw new RuntimeException("Deliberate exception");
        }
    }

    /**
     * Custom filter that always returns {@link FilterReply#NEUTRAL}.
     */
    private static class CustomFilter extends Filter<String> {

        @Override
        public FilterReply decide(String event) {
            return FilterReply.NEUTRAL;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    void addFilter_shouldStoreFilterInAttachableList() {
        // given
        @SuppressWarnings("unchecked")
        Filter<String> filter = mock(Filter.class);
        // when
        appender.addFilter(filter);
        // then
        List<Filter<String>> attached = appender.getCopyOfAttachedFiltersList();
        assertNotNull(attached, "Attached filters list should not be null");
        assertEquals(1, attached.size(), "Exactly one filter should have been added");
        assertSame(filter, attached.get(0), "The stored filter should be the same instance that was added");
    }

    @Test
    void addFilter_multipleCalls_preserveOrder() {
        // given
        @SuppressWarnings("unchecked")
        Filter<String> first = mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> second = mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> third = mock(Filter.class);
        // when
        appender.addFilter(first);
        appender.addFilter(second);
        appender.addFilter(third);
        // then
        List<Filter<String>> attached = appender.getCopyOfAttachedFiltersList();
        assertEquals(3, attached.size(), "Three filters should have been added");
        assertSame(first, attached.get(0), "First filter should be at index 0");
        assertSame(second, attached.get(1), "Second filter should be at index 1");
        assertSame(third, attached.get(2), "Third filter should be at index 2");
    }

    @Test
    void addFilter_nonNullAlwaysAcceptFilter_isStored() {
        // given
        Filter<String> alwaysAccept = new AlwaysAcceptFilter();
        // when
        appender.addFilter(alwaysAccept);
        // then
        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, list.size(), "Filter list size is 1");
        assertSame(alwaysAccept, list.get(0), "List should contain the added filter");
    }

    @Test
    void addFilter_twoFilters_preserveInsertionOrder() {
        // given
        Filter<String> first = new AlwaysAcceptFilter();
        Filter<String> second = new DenyThenAcceptFilter();
        // when
        appender.addFilter(first);
        appender.addFilter(second);
        // then
        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, list.size(), "Filter list size is 2");
        assertSame(first, list.get(0), "First filter should be at index 0");
        assertSame(second, list.get(1), "Second filter should be at index 1");
    }

    @Test
    void addFilter_nullFilter_throwsNullPointerException() {
        // when / then
        assertThrows(NullPointerException.class, () -> appender.addFilter(null), "Passing a null filter should result in NullPointerException");
    }

    @Test
    void addFilter_exceptionThrowingFilter_isStored() {
        // given
        Filter<String> exceptionFilter = new ExceptionThrowingFilter();
        // when
        appender.addFilter(exceptionFilter);
        // then
        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, list.size(), "Filter list size is 1");
        assertSame(exceptionFilter, list.get(0), "List should contain the exception‑throwing filter");
    }

    @Test
    void addFilter_duplicateInstance_storesBothOccurrences() {
        // given
        Filter<String> duplicate = new AlwaysAcceptFilter();
        // when
        appender.addFilter(duplicate);
        // add the same instance again
        appender.addFilter(duplicate);
        // then
        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, list.size(), "Filter list size is 2");
        assertSame(duplicate, list.get(0), "First occurrence should be the same instance");
        assertSame(duplicate, list.get(1), "Second occurrence should also be the same instance");
    }

    @Test
    void addFilter_whenAppenderStarted_stillAddsFilter() {
        // given
        // start the appender first
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started");
        Filter<String> filter = new DenyThenAcceptFilter();
        // when
        appender.addFilter(filter);
        // then
        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, list.size(), "Filter list size is 1 even after start");
        assertSame(filter, list.get(0), "Stored filter should be the one added after start");
    }

    @Test
    void addFilter_customFilter_isStored() {
        // given
        Filter<String> custom = new CustomFilter();
        // when
        appender.addFilter(custom);
        // then
        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, list.size(), "Filter list size is 1");
        assertSame(custom, list.get(0), "List should contain the CustomFilter instance");
    }

    @Test
    void addFilter_sixFilters_exceedsAllowedRepeatsButNoException() {
        // given
        for (int i = 0; i < 6; i++) {
            appender.addFilter(new AlwaysAcceptFilter());
        }
        // when
        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        // then
        assertEquals(6, list.size(), "After adding six filters (ALLOWED_REPEATS is 5) the list size should be 6 and no exception should be thrown");
    }

    @Test
    void getCopyOfAttachedFiltersList_returnsImmutableSnapshot() {
        // given: add first filter and capture snapshot
        Filter<String> first = new AlwaysAcceptFilter();
        appender.addFilter(first);
        List<Filter<String>> snapshot = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, snapshot.size(), "Snapshot size should initially be 1");
        // when: add a second filter
        Filter<String> second = new DenyThenAcceptFilter();
        appender.addFilter(second);
        // then: snapshot remains unchanged, current list reflects both filters
        assertEquals(1, snapshot.size(), "Snapshot list must remain unchanged after subsequent additions");
        List<Filter<String>> current = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, current.size(), "Current list size should be 2 after adding second filter");
        assertSame(first, current.get(0), "First filter should still be at index 0");
        assertSame(second, current.get(1), "Second filter should be at index 1");
    }
}
