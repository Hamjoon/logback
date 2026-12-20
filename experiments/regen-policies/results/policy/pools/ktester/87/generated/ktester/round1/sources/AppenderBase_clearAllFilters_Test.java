package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import java.util.List;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.spi.FilterReply;
import org.mockito.Mockito;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class AppenderBase_clearAllFilters_Test {

    private TestAppender appender;

    @Mock
    private Filter<String> // Mockito will create a mock Filter
    mockFilter;

    /**
     * Concrete implementation of the abstract AppenderBase for testing purposes.
     */
    private static class TestAppender extends AppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op – we are only interested in filter handling.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate a fresh appender before each test.
        appender = new TestAppender();
        // The appender does not need to be started for filter manipulation.
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps GC in larger suites.
        appender = null;
    }

    @Test
    void clearAllFilters_removesAllAttachedFilters() {
        // GIVEN: an appender with a single attached filter
        appender.addFilter(mockFilter);
        List<Filter<String>> beforeClear = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, beforeClear.size(), "There should be exactly one filter attached before clearing.");
        // WHEN: clearAllFilters is invoked
        appender.clearAllFilters();
        // THEN: the filter list should be empty
        List<Filter<String>> afterClear = appender.getCopyOfAttachedFiltersList();
        assertTrue(afterClear.isEmpty(), "Filter list should be empty after clearAllFilters is called.");
    }

    @Test
    void clearAllFilters_whenNoFiltersAttached_leavesListEmpty() {
        // GIVEN: a fresh appender with no filters
        List<Filter<String>> before = appender.getCopyOfAttachedFiltersList();
        assertTrue(before.isEmpty(), "Pre‑condition: filter list should be empty.");
        // WHEN
        appender.clearAllFilters();
        // THEN
        List<Filter<String>> after = appender.getCopyOfAttachedFiltersList();
        assertTrue(after.isEmpty(), "Filter list must remain empty after clearAllFilters().");
    }

    @Test
    void clearAllFilters_removesSingleAttachedFilter() {
        // GIVEN: an appender with a single attached filter
        appender.addFilter(mockFilter);
        assertEquals(1, appender.getCopyOfAttachedFiltersList().size(), "There should be exactly one filter attached before clearing.");
        // WHEN
        appender.clearAllFilters();
        // THEN
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "Filter list should be empty after clearAllFilters() is called.");
    }

    @Test
    void clearAllFilters_removesMultipleAttachedFilters() {
        // GIVEN: an appender with three distinct filters
        Filter<String> filterA = Mockito.mock(Filter.class);
        Filter<String> filterB = Mockito.mock(Filter.class);
        Filter<String> filterC = Mockito.mock(Filter.class);
        appender.addFilter(filterA);
        appender.addFilter(filterB);
        appender.addFilter(filterC);
        assertEquals(3, appender.getCopyOfAttachedFiltersList().size(), "Pre‑condition: three filters should be attached.");
        // WHEN
        appender.clearAllFilters();
        // THEN
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "All filters must be removed; list should be empty.");
    }

    @Test
    void clearAllFilters_isIdempotent() {
        // GIVEN: an appender with two filters
        Filter<String> f1 = Mockito.mock(Filter.class);
        Filter<String> f2 = Mockito.mock(Filter.class);
        appender.addFilter(f1);
        appender.addFilter(f2);
        // first clear – should empty the list
        appender.clearAllFilters();
        // WHEN: clear again
        appender.clearAllFilters();
        // THEN: still empty, no exception thrown
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "Calling clearAllFilters() twice must still result in an empty list.");
    }

    @Test
    void clearAllFilters_allowsSubsequentAdditions() {
        // GIVEN: add two filters and clear them
        Filter<String> f1 = Mockito.mock(Filter.class);
        Filter<String> f2 = Mockito.mock(Filter.class);
        appender.addFilter(f1);
        appender.addFilter(f2);
        appender.clearAllFilters();
        // WHEN: add a new filter after clearing
        Filter<String> newFilter = Mockito.mock(Filter.class);
        appender.addFilter(newFilter);
        // THEN: list contains exactly the newly added filter
        List<Filter<String>> list = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, list.size(), "Exactly one filter should be present after re‑adding.");
        assertSame(newFilter, list.get(0), "The present filter must be the one added after clearing.");
    }

    @Test
    void clearAllFilters_doesNotAffectUnrelatedState() {
        // GIVEN: set name and start the appender
        appender.setName("myAppender");
        appender.start();
        assertTrue(appender.isStarted(), "Pre‑condition: appender must be started.");
        assertEquals("myAppender", appender.getName());
        // Attach a filter to make the internal state non‑trivial
        appender.addFilter(mockFilter);
        assertEquals(1, appender.getCopyOfAttachedFiltersList().size());
        // WHEN
        appender.clearAllFilters();
        // THEN: name and started flag remain unchanged
        assertEquals("myAppender", appender.getName(), "clearAllFilters() must not modify the appender's name.");
        assertTrue(appender.isStarted(), "clearAllFilters() must not change the started flag.");
    }

    @Test
    void clearAllFilters_whenStarted_keepsStartedFlag() {
        // GIVEN: start the appender and add a filter
        appender.start();
        appender.addFilter(mockFilter);
        assertTrue(appender.isStarted(), "Appender should be started before clear.");
        // WHEN
        appender.clearAllFilters();
        // THEN
        assertTrue(appender.isStarted(), "clearAllFilters() must not stop a started appender.");
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "Filter list must be empty after clearing.");
    }

    @Test
    void clearAllFilters_whenStopped_keepsStoppedFlag() {
        // GIVEN: ensure appender is not started and add a filter
        assertFalse(appender.isStarted(), "Appender should be stopped initially.");
        appender.addFilter(mockFilter);
        assertEquals(1, appender.getCopyOfAttachedFiltersList().size());
        // WHEN
        appender.clearAllFilters();
        // THEN
        assertFalse(appender.isStarted(), "clearAllFilters() must not start a stopped appender.");
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "Filter list must be empty after clearing.");
    }

    @Test
    void clearAllFilters_withNullFai_throwsNullPointerException() throws Exception {
        // GIVEN: use reflection to set the private field 'fai' to null
        Field faiField = AppenderBase.class.getDeclaredField("fai");
        faiField.setAccessible(true);
        faiField.set(appender, null);
        // WHEN / THEN: invoking clearAllFilters() should throw NPE
        assertThrows(NullPointerException.class, () -> appender.clearAllFilters(), "Calling clearAllFilters() with a null internal FilterAttachableImpl must throw NullPointerException.");
    }

    @Test
    void clearAllFilters_faiThrowsRuntimeException_propagatesException() throws Exception {
        // GIVEN: create a mock FilterAttachableImpl that throws when clearAllFilters() is called
        @SuppressWarnings("unchecked")
        FilterAttachableImpl<String> mockFai = Mockito.mock(FilterAttachableImpl.class);
        Mockito.doThrow(new RuntimeException("forced exception")).when(mockFai).clearAllFilters();
        // Inject the mock via reflection
        Field faiField = AppenderBase.class.getDeclaredField("fai");
        faiField.setAccessible(true);
        faiField.set(appender, mockFai);
        // WHEN / THEN: the RuntimeException should propagate unchanged
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> appender.clearAllFilters(), "RuntimeException from internal fai should propagate.");
        assertEquals("forced exception", thrown.getMessage(), "Exception message should match the one thrown by the mock.");
    }
}
