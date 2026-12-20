package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderBase#clearAllFilters()}.
 */
public class AppenderBase_clearAllFilters_9_SBTest {

    /**
     * A minimal concrete implementation of {@link AppenderBase} so that we can
     * exercise the filter‑management methods.
     */
    private static class TestAppender extends AppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in filter handling.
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

        // Pre‑condition: both filters are present.
        assertEquals("Two filters should be attached before clearing",
                2, appender.getCopyOfAttachedFiltersList().size());

        // Act: clear all filters.
        appender.clearAllFilters();

        // Assert: the internal filter list is now empty.
        assertTrue("Filter list should be empty after clearAllFilters()",
                appender.getCopyOfAttachedFiltersList().isEmpty());

        // Additionally verify that a new filter can be added after clearing.
        appender.addFilter(filter1);
        assertEquals("One filter should be present after re‑adding",
                1, appender.getCopyOfAttachedFiltersList().size());
    }
}
