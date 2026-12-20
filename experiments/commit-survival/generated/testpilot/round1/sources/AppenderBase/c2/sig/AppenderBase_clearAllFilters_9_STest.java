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
public class AppenderBase_clearAllFilters_9_STest {

    /**
     * Simple concrete implementation of {@link AppenderBase} used for testing.
     */
    private static class TestAppender extends AppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No-op for test
        }
    }

    @Test
    public void testClearAllFilters() {
        // Arrange: create appender and a mock filter
        TestAppender appender = new TestAppender();
        @SuppressWarnings("unchecked")
        Filter<Object> mockFilter = (Filter<Object>) Mockito.mock(Filter.class);
        // make the mock behave like a real filter (optional)
        Mockito.when(mockFilter.decide(Mockito.any())).thenReturn(FilterReply.NEUTRAL);

        // Act: add the filter and verify it is attached
        appender.addFilter(mockFilter);
        assertEquals("Filter should be attached after addFilter()", 1,
                appender.getCopyOfAttachedFiltersList().size());

        // Act: clear all filters
        appender.clearAllFilters();

        // Assert: the filter list is now empty
        assertTrue("Filter list should be empty after clearAllFilters()", 
                appender.getCopyOfAttachedFiltersList().isEmpty());

        // Additional sanity check: we can add a new filter after clearing
        Filter<Object> secondMock = (Filter<Object>) Mockito.mock(Filter.class);
        appender.addFilter(secondMock);
        assertEquals("A new filter should be attachable after clearing", 1,
                appender.getCopyOfAttachedFiltersList().size());
    }
}
