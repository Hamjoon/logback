package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link FilterAttachableImpl#clearAllFilters()}.
 */
public class FilterAttachableImpl_clearAllFilters_2_SBDTest {

    @Test
    public void testClearAllFilters() {
        // Arrange: create a FilterAttachableImpl and attach a mock filter
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Filter<Object> mockFilter = (Filter<Object>) Mockito.mock(Filter.class);
        attachable.addFilter(mockFilter);

        // Pre‑condition: the filter list should contain exactly one filter
        assertThat(attachable.getCopyOfAttachedFiltersList(), Matchers.hasSize(1));

        // Act: clear all filters
        attachable.clearAllFilters();

        // Assert: the filter list must be empty after the clear operation
        assertThat(attachable.getCopyOfAttachedFiltersList(), Matchers.hasSize(0));
        assertTrue(attachable.getCopyOfAttachedFiltersList().isEmpty());
    }
}
