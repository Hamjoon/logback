package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderBase#clearAllFilters()}.
 */
public class AppenderBase_clearAllFilters_9_SBTest {

    /**
     * A minimal concrete implementation of {@link AppenderBase} so that we can
     * exercise the filter‑handling logic.
     */
    private static class TestAppender extends AppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in filter management.
        }
    }

    @Test
    public void testClearAllFilters() {
        // Arrange: create appender and attach a mock filter.
        TestAppender appender = new TestAppender();
        @SuppressWarnings("unchecked")
        Filter<Object> mockFilter = Mockito.mock(Filter.class);
        Mockito.when(mockFilter.decide(Mockito.any())).thenReturn(FilterReply.NEUTRAL);

        // Verify that the filter list is initially empty.
        assertTrue("Filter list should start empty", appender.getCopyOfAttachedFiltersList().isEmpty());

        // Act: add a filter and ensure it is stored.
        appender.addFilter(mockFilter);
        assertEquals("Filter list should contain one element after add", 1,
                appender.getCopyOfAttachedFiltersList().size());

        // Act: clear all filters.
        appender.clearAllFilters();

        // Assert: the filter list must be empty again.
        assertTrue("Filter list should be empty after clearAllFilters()", appender.getCopyOfAttachedFiltersList().isEmpty());

        // Additional sanity check: calling clearAllFilters when no filters are present should not throw.
        appender.clearAllFilters(); // should be a no‑op, no exception expected.
    }
}
