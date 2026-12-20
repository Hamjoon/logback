package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.spi.FilterReply;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppenderBase_clearAllFilters_Test {

    private TestAppender appender;

    @Mock
    private Filter<String> mockFilter;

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
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        appender = null;
    }

    @Test
    void clearAllFilters_removesAllPreviouslyAddedFilters() {
        // given: a filter is attached to the appender
        appender.addFilter(mockFilter);
        List<Filter<String>> beforeClear = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, beforeClear.size(), "Pre‑condition: exactly one filter should be attached before clearing.");
        // when: clearAllFilters is invoked
        appender.clearAllFilters();
        // then: the internal filter list must be empty
        List<Filter<String>> afterClear = appender.getCopyOfAttachedFiltersList();
        assertTrue(afterClear.isEmpty(), "After clearAllFilters() the attached filter list should be empty.");
        // and: a new filter can be added again without issues
        appender.addFilter(mockFilter);
        List<Filter<String>> afterReAdd = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, afterReAdd.size(), "A filter should be attachable after the previous ones were cleared.");
    }

    /* --------------------------------------------------------------
     *  1. clearAllFilters_whenNoFilters
     * -------------------------------------------------------------- */
    @Test
    void clearAllFilters_whenNoFilters_isNoOpAndReturnsNeutral() {
        // pre‑condition: freshly created appender has an empty filter list
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "Filter list should be empty before clearAllFilters.");
        // when
        appender.clearAllFilters();
        // then – still empty
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "Filter list must remain empty after clearAllFilters on a clean appender.");
        // and – decision for any event is NEUTRAL
        FilterReply reply = appender.getFilterChainDecision("any event");
        assertEquals(FilterReply.NEUTRAL, reply, "With no filters the chain decision must be NEUTRAL.");
    }

    /* --------------------------------------------------------------
     *  2. clearAllFilters_afterAddingFilters
     * -------------------------------------------------------------- */
    @Test
    void clearAllFilters_afterAddingFilters_removesAllAndDecisionIsNeutral() {
        // given: two filters (one ACCEPT, one DENY) – we only need them attached
        Filter<String> acceptFilter = mock(Filter.class);
        when(acceptFilter.decide(any())).thenReturn(FilterReply.ACCEPT);
        Filter<String> denyFilter = mock(Filter.class);
        when(denyFilter.decide(any())).thenReturn(FilterReply.DENY);
        appender.addFilter(acceptFilter);
        appender.addFilter(denyFilter);
        assertEquals(2, appender.getCopyOfAttachedFiltersList().size(), "Two filters should be attached before clearing.");
        // when
        appender.clearAllFilters();
        // then
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "All filters must be removed after clearAllFilters.");
        // and – chain decision falls back to NEUTRAL
        FilterReply reply = appender.getFilterChainDecision("event");
        assertEquals(FilterReply.NEUTRAL, reply, "After clearing filters the decision must be NEUTRAL.");
    }

    @Test
    void clearAllFilters_afterAddingFiltersAndStarting_appenderClearsRegardlessOfState() {
        // given: add a filter and start the appender
        appender.addFilter(mockFilter);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started.");
        // when
        appender.clearAllFilters();
        // then
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "Filter list must be empty even after the appender has been started.");
    }

    /* --------------------------------------------------------------
     *  3. clearAllFilters_whenFilterStopThrowsRuntimeException
     * -------------------------------------------------------------- */
    @Test
    void clearAllFilters_whenFilterStopThrowsRuntimeException_propagatesException() {
        // given: a filter whose stop() throws RuntimeException
        Filter<String> badFilter = new Filter<String>() {

            @Override
            public FilterReply decide(String event) {
                return FilterReply.NEUTRAL;
            }

            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                throw new RuntimeException("stop failure");
            }
        };
        appender.addFilter(badFilter);
        // when / then: clearAllFilters should let the exception bubble up
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.clearAllFilters(), "clearAllFilters must propagate RuntimeException from filter.stop()");
        assertEquals("stop failure", ex.getMessage());
    }

    /* --------------------------------------------------------------
     *  4. clearAllFilters_whenInternalFilterListContainsNull
     * -------------------------------------------------------------- */
    @Test
    void clearAllFilters_whenInternalFilterListContainsNull_throwsNullPointerException() throws Exception {
        // given: use reflection to inject a null entry into the internal FilterAttachableImpl list
        Field faiField = AppenderBase.class.getDeclaredField("fai");
        faiField.setAccessible(true);
        @SuppressWarnings("unchecked")
        FilterAttachableImpl<String> fai = (FilterAttachableImpl<String>) faiField.get(appender);
        // The concrete implementation of FilterAttachableImpl keeps its filters in a List named "filters".
        // We obtain that list via reflection and insert a null.
        Field filtersField = FilterAttachableImpl.class.getDeclaredField("filters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Filter<String>> internalList = (List<Filter<String>>) filtersField.get(fai);
        // corrupt the internal state
        internalList.add(null);
        // when / then: clearAllFilters should encounter the null and throw NPE
        assertThrows(NullPointerException.class, () -> appender.clearAllFilters(), "clearAllFilters is expected to throw NPE when encountering a null filter.");
    }

    /* --------------------------------------------------------------
     *  5. clearAllFilters_whenAppenderIsStopped
     * -------------------------------------------------------------- */
    @Test
    void clearAllFilters_whenAppenderIsStopped_completesWithoutException() {
        // given: stop the appender (it is not started yet, but stop() should be safe)
        appender.stop();
        assertFalse(appender.isStarted(), "Appender should be stopped.");
        // when / then: method must not throw
        assertDoesNotThrow(() -> appender.clearAllFilters(), "clearAllFilters should succeed even when the appender is stopped.");
    }
}
