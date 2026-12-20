package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link UnsynchronizedAppenderBase#clearAllFilters()}.
 */
public class UnsynchronizedAppenderBase_clearAllFilters_9_SBTest {

    /**
     * A minimal concrete implementation of {@link UnsynchronizedAppenderBase}
     * required for instantiation in the test.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: this test only exercises filter handling.
        }
    }

    @Test
    public void testClearAllFilters() {
        // Arrange: create appender and attach a mock filter.
        TestAppender appender = new TestAppender();
        @SuppressWarnings("unchecked")
        Filter<Object> mockFilter = (Filter<Object>) Mockito.mock(Filter.class);
        appender.addFilter(mockFilter);

        // Pre‑condition: the filter list should contain exactly one element.
        assertThat(appender.getCopyOfAttachedFiltersList(), Matchers.hasSize(1));

        // Act: clear all filters.
        appender.clearAllFilters();

        // Assert: the filter list must now be empty.
        assertThat(appender.getCopyOfAttachedFiltersList(), Matchers.empty());
    }
}
