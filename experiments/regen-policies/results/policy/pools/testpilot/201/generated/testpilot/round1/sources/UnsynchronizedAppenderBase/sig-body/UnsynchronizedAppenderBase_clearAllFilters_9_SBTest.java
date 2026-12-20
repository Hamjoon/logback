package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link UnsynchronizedAppenderBase#clearAllFilters()}.
 */
public class UnsynchronizedAppenderBase_clearAllFilters_9_SBTest {

    @Test
    public void testClearAllFilters() {
        // Create a concrete instance of the abstract UnsynchronizedAppenderBase
        UnsynchronizedAppenderBase<String> appender = new UnsynchronizedAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for testing
            }
        };

        // Create mock filters and attach them
        @SuppressWarnings("unchecked")
        Filter<String> filter1 = (Filter<String>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> filter2 = (Filter<String>) Mockito.mock(Filter.class);

        appender.addFilter(filter1);
        appender.addFilter(filter2);

        // Verify that the filters are attached
        assertEquals("Two filters should be attached before clearing", 2,
                appender.getCopyOfAttachedFiltersList().size());

        // Invoke the method under test
        appender.clearAllFilters();

        // Verify that all filters have been removed
        assertTrue("Filter list should be empty after clearAllFilters()", 
                appender.getCopyOfAttachedFiltersList().isEmpty());
    }
}
