package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class FilterAttachableImpl_clearAllFilters_2_SBTest {

    @Test
    public void testClearAllFilters() {
        // Create a FilterAttachableImpl instance for a generic type (Object)
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        // Add a couple of mock filters
        @SuppressWarnings("unchecked")
        Filter<Object> filter1 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> filter2 = (Filter<Object>) Mockito.mock(Filter.class);
        attachable.addFilter(filter1);
        attachable.addFilter(filter2);

        // Verify that the filters were attached
        assertThat(attachable.getCopyOfAttachedFiltersList(), Matchers.hasSize(2));

        // Clear all filters
        attachable.clearAllFilters();

        // Verify that the filter list is now empty
        assertThat(attachable.getCopyOfAttachedFiltersList(), Matchers.hasSize(0));
    }
}
