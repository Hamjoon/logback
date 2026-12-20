package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FilterAttachableImpl#clearAllFilters()}.
 */
public class FilterAttachableImpl_clearAllFilters_2_STest {

    @Test
    public void testClearAllFilters() {
        // Arrange: create a FilterAttachableImpl instance and add two mock filters.
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<Object>();
        @SuppressWarnings("unchecked")
        Filter<Object> filter1 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> filter2 = (Filter<Object>) Mockito.mock(Filter.class);

        attachable.addFilter(filter1);
        attachable.addFilter(filter2);

        // Pre‑condition: the filters list should contain the two added filters.
        assertThat("filters should be added", attachable.getCopyOfAttachedFiltersList().size(), is(2));

        // Act: clear all filters.
        attachable.clearAllFilters();

        // Assert: the internal filter list must be empty after clearing.
        assertThat("filters should be cleared", attachable.getCopyOfAttachedFiltersList(), is(empty()));
        // Additionally, the size should be zero.
        assertEquals("size after clearAllFilters should be zero", 0, attachable.getCopyOfAttachedFiltersList().size());
    }
}
