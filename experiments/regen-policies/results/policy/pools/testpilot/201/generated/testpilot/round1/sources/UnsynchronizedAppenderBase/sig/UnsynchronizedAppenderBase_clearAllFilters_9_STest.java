package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link UnsynchronizedAppenderBase#clearAllFilters()}.
 */
public class UnsynchronizedAppenderBase_clearAllFilters_9_STest {

    /**
     * Verifies that {@code clearAllFilters()} removes all previously attached filters.
     */
    @Test
    public void testClearAllFilters() {
        // Create a concrete instance of the abstract UnsynchronizedAppenderBase
        UnsynchronizedAppenderBase<Object> appender = new UnsynchronizedAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No-op for the purpose of this test
            }
        };

        // Simple filter that always returns NEUTRAL
        class DummyFilter extends Filter<Object> {
            @Override
            public FilterReply decide(Object event) {
                return FilterReply.NEUTRAL;
            }
        }

        // Attach two filters
        DummyFilter filter1 = new DummyFilter();
        DummyFilter filter2 = new DummyFilter();
        appender.addFilter(filter1);
        appender.addFilter(filter2);

        // Verify that both filters are attached
        List<Filter<Object>> attachedBeforeClear = appender.getCopyOfAttachedFiltersList();
        assertEquals("Two filters should be attached before clearing", 2, attachedBeforeClear.size());
        assertTrue("First filter should be present", attachedBeforeClear.contains(filter1));
        assertTrue("Second filter should be present", attachedBeforeClear.contains(filter2));

        // Clear all filters
        appender.clearAllFilters();

        // Verify that the filter list is now empty
        List<Filter<Object>> attachedAfterClear = appender.getCopyOfAttachedFiltersList();
        assertTrue("Filter list should be empty after clearAllFilters()", attachedAfterClear.isEmpty());

        // Adding a new filter after clearing should work normally
        DummyFilter filter3 = new DummyFilter();
        appender.addFilter(filter3);
        List<Filter<Object>> attachedAfterAdd = appender.getCopyOfAttachedFiltersList();
        assertEquals("Exactly one filter should be attached after adding post‑clear", 1, attachedAfterAdd.size());
        assertSame("The newly added filter should be the one we attached", filter3, attachedAfterAdd.get(0));
    }
}
