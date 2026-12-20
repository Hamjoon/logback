package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.List;

/**
 * Tests for {@link AppenderBase#clearAllFilters()}.
 */
public class AppenderBase_clearAllFilters_9_SBTest {

    /**
     * A minimal concrete implementation of {@link AppenderBase} so that we can
     * instantiate it and exercise the filter‑management methods.
     */
    private static class TestAppender extends AppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need the filter handling logic.
        }
    }

    @Test
    public void testClearAllFilters() {
        // Arrange: create an appender and attach two mock filters.
        TestAppender appender = new TestAppender();

        @SuppressWarnings("unchecked")
        Filter<Object> filter1 = Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> filter2 = Mockito.mock(Filter.class);

        appender.addFilter(filter1);
        appender.addFilter(filter2);

        // Verify that the filters are indeed attached.
        List<Filter<Object>> beforeClear = appender.getCopyOfAttachedFiltersList();
        assertEquals("Two filters should be attached before clearing", 2, beforeClear.size());
        assertTrue("First filter should be present", beforeClear.contains(filter1));
        assertTrue("Second filter should be present", beforeClear.contains(filter2));

        // Act: clear all filters.
        appender.clearAllFilters();

        // Assert: the internal filter list must be empty.
        List<Filter<Object>> afterClear = appender.getCopyOfAttachedFiltersList();
        assertTrue("Filter list should be empty after clearAllFilters()", afterClear.isEmpty());
    }
}
