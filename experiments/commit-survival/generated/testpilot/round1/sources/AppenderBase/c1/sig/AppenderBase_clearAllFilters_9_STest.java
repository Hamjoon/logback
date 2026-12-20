package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.List;

/**
 * Tests for {@link AppenderBase#clearAllFilters()}.
 */
public class AppenderBase_clearAllFilters_9_STest {

    @Test
    public void testClearAllFilters() {
        // Create a concrete AppenderBase instance (append does nothing for the test)
        AppenderBase<Object> appender = new AppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no-op
            }
        };

        // Verify that the filter list is initially empty
        List<Filter<Object>> initialFilters = appender.getCopyOfAttachedFiltersList();
        assertTrue("Filter list should start empty", initialFilters.isEmpty());

        // Create a mock filter and add it to the appender
        @SuppressWarnings("unchecked")
        Filter<Object> mockFilter = (Filter<Object>) Mockito.mock(Filter.class);
        Mockito.when(mockFilter.decide(Mockito.any())).thenReturn(FilterReply.NEUTRAL);
        appender.addFilter(mockFilter);

        // After adding, the filter list should contain exactly one filter (the mock)
        List<Filter<Object>> afterAdd = appender.getCopyOfAttachedFiltersList();
        assertEquals("Filter list should contain one filter after add", 1, afterAdd.size());
        assertSame("The stored filter should be the mock we added", mockFilter, afterAdd.get(0));

        // Now clear all filters
        appender.clearAllFilters();

        // The filter list should be empty again
        List<Filter<Object>> afterClear = appender.getCopyOfAttachedFiltersList();
        assertTrue("Filter list should be empty after clearAllFilters", afterClear.isEmpty());

        // Adding a new filter after clearing should work normally
        Filter<Object> secondMock = (Filter<Object>) Mockito.mock(Filter.class);
        Mockito.when(secondMock.decide(Mockito.any())).thenReturn(FilterReply.NEUTRAL);
        appender.addFilter(secondMock);
        List<Filter<Object>> afterSecondAdd = appender.getCopyOfAttachedFiltersList();
        assertEquals("Filter list should contain one filter after re‑adding", 1, afterSecondAdd.size());
        assertSame("The stored filter should be the second mock", secondMock, afterSecondAdd.get(0));
    }
}
