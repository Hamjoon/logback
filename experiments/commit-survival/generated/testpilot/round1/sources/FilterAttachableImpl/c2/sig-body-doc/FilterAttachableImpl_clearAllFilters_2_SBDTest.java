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
        // Create a concrete instance of FilterAttachableImpl (type parameter can be Object)
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<Object>();

        // Create mock filters
        Filter<Object> filter1 = Mockito.mock(Filter.class);
        Filter<Object> filter2 = Mockito.mock(Filter.class);

        // Add filters to the attachable
        attachable.addFilter(filter1);
        attachable.addFilter(filter2);

        // Verify that the filters were added
        assertThat(attachable.getCopyOfAttachedFiltersList(), Matchers.hasSize(2));

        // Clear all filters
        attachable.clearAllFilters();

        // Verify that the filter list is now empty
        assertThat(attachable.getCopyOfAttachedFiltersList(), Matchers.hasSize(0));

        // Adding a filter after clearing should work again
        attachable.addFilter(filter1);
        assertThat(attachable.getCopyOfAttachedFiltersList(), Matchers.hasSize(1));
    }
}
