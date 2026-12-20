package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import org.mockito.Mockito;

/**
 * Tests for {@link UnsynchronizedAppenderBase#clearAllFilters()}.
 */
public class UnsynchronizedAppenderBase_clearAllFilters_9_SBTest {

    /**
     * Minimal concrete appender used for testing the filter‑handling logic.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need the filter management behaviour.
        }
    }

    @Test
    public void testClearAllFilters() {
        // Arrange: create appender and attach a mock filter.
        TestAppender appender = new TestAppender();
        @SuppressWarnings("unchecked")
        Filter<Object> mockFilter = Mockito.mock(Filter.class);
        appender.addFilter(mockFilter);

        // Verify that the filter was indeed added.
        List<Filter<Object>> attachedBefore = appender.getCopyOfAttachedFiltersList();
        assertEquals("One filter should be attached before clearing", 1, attachedBefore.size());
        assertSame("The attached filter should be the mock we added", mockFilter, attachedBefore.get(0));

        // Act: clear all filters.
        appender.clearAllFilters();

        // Assert: the filter list should now be empty.
        List<Filter<Object>> attachedAfter = appender.getCopyOfAttachedFiltersList();
        assertTrue("No filters should remain after clearAllFilters()", attachedAfter.isEmpty());
    }
}
