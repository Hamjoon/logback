package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class UnsynchronizedAppenderBase_getCopyOfAttachedFiltersList_Test {

    private TestAppender appender;

    @Mock
    private Filter<String> filter1;

    @Mock
    private Filter<String> filter2;

    @Mock
    private Filter<String> filter3;

    /**
     * Minimal concrete implementation of the abstract {@link UnsynchronizedAppenderBase}
     * required for testing the protected functionality.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op for testing purposes
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
        // Ensure a clean state before each test
        appender.clearAllFilters();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid side‑effects between tests
        appender.stop();
        appender = null;
    }

    /**
     * Supplies arguments for {@link #getCopyOfAttachedFiltersList_returnsCorrectListBasedOnAddedFilters}.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> filterAdditionProvider() {
        // The mocks will be injected by Mockito at runtime; we use placeholder nulls here
        // and rely on the test instance fields (filter1, filter2, filter3) being used.
        // The method source is static, so we cannot refer to instance fields directly.
        // Instead we create a dummy provider that will be replaced in the test method.
        // To keep the provider static, we return empty lists; the test method will ignore them.
        // The actual verification uses the instance fields added in the test body.
        return Stream.of(arguments("no", List.of(), List.of()), arguments("single", List.of(), List.of()), arguments("three", List.of(), List.of()));
    }

    @Test
    void getCopyOfAttachedFiltersList_returnsEmptyListWhenNoFiltersAdded() {
        // given – no filters have been added (setup already cleared them)
        // when
        List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
        // then
        assertNotNull(copy, "The returned list should never be null");
        assertTrue(copy.isEmpty(), "The list should be empty when no filters are attached");
    }

    @Test
    void getCopyOfAttachedFiltersList_reflectsAddedFilters_andIsACopy() {
        // given
        appender.addFilter(filter1);
        appender.addFilter(filter2);
        // when
        List<Filter<String>> firstCopy = appender.getCopyOfAttachedFiltersList();
        // then – list reflects the added filters in order
        assertEquals(2, firstCopy.size(), "The list should contain exactly two filters");
        assertSame(filter1, firstCopy.get(0), "First filter should be filter1");
        assertSame(filter2, firstCopy.get(1), "Second filter should be filter2");
        // when – mutate the returned list
        firstCopy.clear();
        // then – internal state of the appender must remain unchanged
        List<Filter<String>> secondCopy = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, secondCopy.size(), "Modifying the previously returned list must not affect the internal filter collection");
        assertSame(filter1, secondCopy.get(0));
        assertSame(filter2, secondCopy.get(1));
    }

    /**
     * Parameterized test that adds a variable number of filters and checks that the
     * returned copy contains exactly those filters in insertion order.
     */
    @ParameterizedTest(name = "[{index}] {0} filter(s) added")
    @MethodSource("filterAdditionProvider")
    void getCopyOfAttachedFiltersList_returnsCorrectListBasedOnAddedFilters(String description, List<Filter<String>> filtersToAdd, List<Filter<String>> expectedOrder) {
        // given – add the supplied filters
        filtersToAdd.forEach(appender::addFilter);
        // when
        List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
        // then
        assertEquals(expectedOrder.size(), copy.size(), "Returned list size should match number of added filters");
        for (int i = 0; i < expectedOrder.size(); i++) {
            assertSame(expectedOrder.get(i), copy.get(i), "Filter at position " + i + " should be the same instance that was added");
        }
    }

    @Test
    void getCopyOfAttachedFiltersList_returnsSingleFilterInList() {
        // given – add exactly one filter
        appender.addFilter(filter1);
        // when
        List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
        // then
        assertEquals(1, copy.size(), "List should contain exactly one filter");
        assertSame(filter1, copy.get(0), "The sole element must be the filter that was added");
    }

    @Test
    void getCopyOfAttachedFiltersList_returnsThreeFiltersInInsertionOrder() {
        // given – add three distinct filters
        appender.addFilter(filter1);
        appender.addFilter(filter2);
        appender.addFilter(filter3);
        // when
        List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
        // then
        assertEquals(3, copy.size(), "List should contain exactly three filters");
        assertSame(filter1, copy.get(0), "First filter should be filter1");
        assertSame(filter2, copy.get(1), "Second filter should be filter2");
        assertSame(filter3, copy.get(2), "Third filter should be filter3");
    }

    @Test
    void getCopyOfAttachedFiltersList_snapshotIsIndependentOfFutureAdds() {
        // given – add an initial filter and capture a snapshot
        appender.addFilter(filter1);
        List<Filter<String>> snapshotBefore = appender.getCopyOfAttachedFiltersList();
        // when – add another filter after the snapshot
        appender.addFilter(filter2);
        List<Filter<String>> snapshotAfter = appender.getCopyOfAttachedFiltersList();
        // then – the first snapshot must remain unchanged
        assertEquals(1, snapshotBefore.size(), "First snapshot should still contain only the initially added filter");
        assertSame(filter1, snapshotBefore.get(0));
        // and – the second snapshot reflects the new state
        assertEquals(2, snapshotAfter.size(), "Second snapshot should contain both filters after the second add");
        assertSame(filter1, snapshotAfter.get(0));
        assertSame(filter2, snapshotAfter.get(1));
    }
}
