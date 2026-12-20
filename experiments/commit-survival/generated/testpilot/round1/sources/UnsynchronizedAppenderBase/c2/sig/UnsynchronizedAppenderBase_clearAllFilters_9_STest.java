package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link UnsynchronizedAppenderBase#clearAllFilters()}.
 */
public class UnsynchronizedAppenderBase_clearAllFilters_9_STest {

    @Test
    public void testClearAllFilters() {
        // Create a concrete instance of the abstract UnsynchronizedAppenderBase
        UnsynchronizedAppenderBase<Object> appender = new UnsynchronizedAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }
        };

        // Add two mock filters
        @SuppressWarnings("unchecked")
        Filter<Object> filter1 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> filter2 = (Filter<Object>) Mockito.mock(Filter.class);
        appender.addFilter(filter1);
        appender.addFilter(filter2);

        // Verify that the filters are attached
        assertEquals("Two filters should be attached before clearing", 2,
                appender.getCopyOfAttachedFiltersList().size());

        // Clear all filters
        appender.clearAllFilters();

        // Verify that the filter list is now empty
        assertTrue("Filter list should be empty after clearAllFilters()", 
                appender.getCopyOfAttachedFiltersList().isEmpty());

        // Adding a new filter after clearing should work normally
        Filter<Object> filter3 = (Filter<Object>) Mockito.mock(Filter.class);
        appender.addFilter(filter3);
        assertEquals("One filter should be attached after adding a new one", 1,
                appender.getCopyOfAttachedFiltersList().size());
    }
}
