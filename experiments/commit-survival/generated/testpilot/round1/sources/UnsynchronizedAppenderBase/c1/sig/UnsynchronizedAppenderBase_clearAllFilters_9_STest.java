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

    // Minimal concrete implementation of the abstract UnsynchronizedAppenderBase
    private static class TestAppender extends UnsynchronizedAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No-op for testing filter management only
        }
    }

    @Test
    public void testClearAllFilters() {
        // Arrange: create appender and attach two mock filters
        TestAppender appender = new TestAppender();

        @SuppressWarnings("unchecked")
        Filter<Object> filter1 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> filter2 = (Filter<Object>) Mockito.mock(Filter.class);

        appender.addFilter(filter1);
        appender.addFilter(filter2);

        // Pre‑condition: both filters are attached
        assertEquals("Two filters should be attached before clearing", 2,
                appender.getCopyOfAttachedFiltersList().size());

        // Act: clear all filters
        appender.clearAllFilters();

        // Assert: the filter list is empty
        assertTrue("Filter list should be empty after clearAllFilters()", 
                appender.getCopyOfAttachedFiltersList().isEmpty());

        // Additional check: a new filter can be added after clearing
        @SuppressWarnings("unchecked")
        Filter<Object> filter3 = (Filter<Object>) Mockito.mock(Filter.class);
        appender.addFilter(filter3);
        assertEquals("One filter should be attached after adding post‑clear", 1,
                appender.getCopyOfAttachedFiltersList().size());
        assertSame("The attached filter should be the one just added", filter3,
                appender.getCopyOfAttachedFiltersList().get(0));
    }
}
