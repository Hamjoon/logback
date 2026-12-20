package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class AppenderBase_clearAllFilters_9_SBTest {

    // Minimal concrete implementation of the abstract AppenderBase
    private static class TestAppender extends AppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No-op for testing filter management only
        }
    }

    @Test
    public void testClearAllFilters() {
        // Arrange: create appender and two mock filters
        TestAppender appender = new TestAppender();
        Filter<Object> filter1 = Mockito.mock(Filter.class);
        Filter<Object> filter2 = Mockito.mock(Filter.class);

        // Act: add the filters
        appender.addFilter(filter1);
        appender.addFilter(filter2);

        // Assert: both filters are attached
        List<Filter<Object>> attachedBeforeClear = appender.getCopyOfAttachedFiltersList();
        assertEquals("Two filters should be attached before clearing", 2, attachedBeforeClear.size());
        assertTrue("First filter should be present", attachedBeforeClear.contains(filter1));
        assertTrue("Second filter should be present", attachedBeforeClear.contains(filter2));

        // Act: clear all filters
        appender.clearAllFilters();

        // Assert: no filters remain attached
        List<Filter<Object>> attachedAfterClear = appender.getCopyOfAttachedFiltersList();
        assertTrue("All filters should be cleared", attachedAfterClear.isEmpty());

        // Additional sanity check: adding a new filter after clearing works
        Filter<Object> filter3 = Mockito.mock(Filter.class);
        appender.addFilter(filter3);
        List<Filter<Object>> attachedAfterReadd = appender.getCopyOfAttachedFiltersList();
        assertEquals("One filter should be attached after re‑adding", 1, attachedAfterReadd.size());
        assertTrue("Re‑added filter should be present", attachedAfterReadd.contains(filter3));
    }
}
