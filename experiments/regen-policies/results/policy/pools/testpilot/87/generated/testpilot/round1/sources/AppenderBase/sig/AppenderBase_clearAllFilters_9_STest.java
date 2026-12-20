package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderBase#clearAllFilters()}.
 */
public class AppenderBase_clearAllFilters_9_STest {

    /**
     * Minimal concrete implementation of {@link AppenderBase} so that we can
     * instantiate it and exercise the filter‑handling logic.
     */
    private static class MyAppender extends AppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing filter management only.
        }
    }

    @Test
    public void testClearAllFilters() {
        // Arrange: create appender and attach two mock filters.
        MyAppender appender = new MyAppender();
        @SuppressWarnings("unchecked")
        Filter<Object> filter1 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> filter2 = (Filter<Object>) Mockito.mock(Filter.class);

        appender.addFilter(filter1);
        appender.addFilter(filter2);

        // Pre‑condition: both filters are attached.
        assertEquals("Two filters should be attached before clearing",
                2, appender.getCopyOfAttachedFiltersList().size());

        // Act: clear all filters.
        appender.clearAllFilters();

        // Assert: the internal filter list is empty.
        assertTrue("Filter list should be empty after clearAllFilters()",
                appender.getCopyOfAttachedFiltersList().isEmpty());

        // Additional sanity check: after clearing we can add a new filter again.
        appender.addFilter(filter1);
        assertEquals("One filter should be present after re‑adding",
                1, appender.getCopyOfAttachedFiltersList().size());
    }
}
