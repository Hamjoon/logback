package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UnsynchronizedAppenderBase_clearAllFilters_Test {

    private TestAppender appender;

    /**
     * Minimal concrete implementation of the abstract class under test.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op – we are only interested in filter handling.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
        // The appender does not need to be started for most filter‑related tests,
        // but individual tests will start it when required.
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC and avoid accidental reuse.
        appender = null;
    }

    @Test
    void clearAllFilters_removesAllPreviouslyAddedFilters() {
        // given: two mock filters are attached to the appender
        Filter<String> filter1 = mock(Filter.class);
        Filter<String> filter2 = mock(Filter.class);
        appender.addFilter(filter1);
        appender.addFilter(filter2);
        List<Filter<String>> beforeClear = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, beforeClear.size(), "Pre‑condition: two filters should be attached");
        // when: clearAllFilters is invoked
        appender.clearAllFilters();
        // then: the internal filter list must be empty
        List<Filter<String>> afterClear = appender.getCopyOfAttachedFiltersList();
        assertTrue(afterClear.isEmpty(), "All filters should have been removed");
    }

    @Test
    void clearAllFilters_onAppenderWithNoFilters_isIdempotent() {
        // given: an appender with no filters attached
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "Pre‑condition: no filters should be attached");
        // when: clearAllFilters is called
        appender.clearAllFilters();
        // then: still no filters and no exception is thrown
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "Calling clearAllFilters on an empty filter list should leave it empty");
    }

    /**
     * Test case 1 – fresh appender with no filters attached.
     * Expected: filter list remains empty, started flag stays false, name stays null.
     */
    @Test
    void clearAllFilters_onFreshAppender_leavesStateUnchanged() {
        // Pre‑condition checks
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "Filter list should be empty initially");
        assertFalse(appender.isStarted(), "Appender should not be started initially");
        assertNull(appender.getName(), "Appender name should be null initially");
        // When
        appender.clearAllFilters();
        // Then
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "Filter list must remain empty after clearAllFilters");
        assertFalse(appender.isStarted(), "Started flag must remain false");
        assertNull(appender.getName(), "Name must remain null");
    }

    /**
     * Test case 2 – three filters attached, appender started and named,
     * then clearAllFilters().
     * Expected: filter list empty, started flag true, name unchanged.
     */
    @Test
    void clearAllFilters_afterAddingFiltersAndStarting_appenderStaysStartedAndNamed() {
        // given: attach three distinct mock filters
        Filter<String> f1 = mock(Filter.class);
        Filter<String> f2 = mock(Filter.class);
        Filter<String> f3 = mock(Filter.class);
        appender.addFilter(f1);
        appender.addFilter(f2);
        appender.addFilter(f3);
        assertEquals(3, appender.getCopyOfAttachedFiltersList().size(), "Pre‑condition: three filters should be attached");
        // set name and start the appender
        appender.setName("TestAppender");
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started");
        assertEquals("TestAppender", appender.getName(), "Name should be set before clear");
        // when
        appender.clearAllFilters();
        // then
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "All filters must be removed after clearAllFilters");
        assertTrue(appender.isStarted(), "Started flag must remain true after clear");
        assertEquals("TestAppender", appender.getName(), "Appender name must remain unchanged after clear");
    }

    /**
     * Test case 3 – after clearing filters, the appender must accept new filters.
     * Expected: after clear, adding a new filter results in a list size of 1.
     */
    @Test
    void clearAllFilters_allowsAddingNewFiltersAfterClear() {
        // given: attach a single filter and clear it
        Filter<String> initial = mock(Filter.class);
        appender.addFilter(initial);
        assertEquals(1, appender.getCopyOfAttachedFiltersList().size(), "Pre‑condition: one filter should be attached");
        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "Filter list should be empty after clear");
        // when: add a new filter
        Filter<String> newFilter = mock(Filter.class);
        appender.addFilter(newFilter);
        // then
        List<Filter<String>> afterAdd = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, afterAdd.size(), "Exactly one filter should be present after adding post‑clear");
        assertSame(newFilter, afterAdd.get(0), "The newly added filter must be the one stored");
    }

    /**
     * Test case 4 – clearAllFilters must not modify unrelated properties.
     * Expected: started flag and name remain the same before and after the call.
     */
    @Test
    void clearAllFilters_doesNotAffectUnrelatedProperties() {
        // given: start the appender and set a name
        appender.setName("AppenderX");
        appender.start();
        boolean startedBefore = appender.isStarted();
        String nameBefore = appender.getName();
        // also attach a filter to ensure clearAllFilters has something to remove
        appender.addFilter(mock(Filter.class));
        assertEquals(1, appender.getCopyOfAttachedFiltersList().size(), "Pre‑condition: one filter should be attached");
        // when
        appender.clearAllFilters();
        // then
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "Filter list must be empty after clear");
        assertEquals(startedBefore, appender.isStarted(), "Started flag must be unchanged by clearAllFilters");
        assertEquals(nameBefore, appender.getName(), "Appender name must be unchanged by clearAllFilters");
    }
}
